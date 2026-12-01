"""Endpoints del recurso planes de membresía."""

from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import Plan, PlanCreate, PlanPublic

router = APIRouter(prefix="/planes", tags=["Planes"])


def obtener_plan_o_404(plan_id: int, session: Session) -> Plan:
    """Busca un plan por id o responde 404 si no existe."""
    plan = session.get(Plan, plan_id)
    if plan is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe el plan con id {plan_id}",
        )
    return plan


def validar_nombre_unico(nombre: str, session: Session, plan_id: int | None = None) -> None:
    """Responde 409 si otro plan ya usa el mismo nombre."""
    consulta = select(Plan).where(Plan.nombre == nombre)
    if plan_id is not None:
        consulta = consulta.where(Plan.id != plan_id)
    if session.exec(consulta).first() is not None:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail=f"Ya existe un plan llamado '{nombre}'",
        )


@router.get("", response_model=list[PlanPublic], summary="Listar planes")
def listar_planes(
    session: SessionDep,
    offset: Annotated[int, Query(ge=0)] = 0,
    limit: Annotated[int, Query(ge=1, le=100)] = 20,
):
    """Devuelve los planes de forma paginada."""
    return session.exec(select(Plan).offset(offset).limit(limit)).all()


@router.get("/{plan_id}", response_model=PlanPublic, summary="Consultar un plan")
def consultar_plan(plan_id: int, session: SessionDep):
    """Devuelve un plan por su id."""
    return obtener_plan_o_404(plan_id, session)


@router.post(
    "",
    response_model=PlanPublic,
    status_code=status.HTTP_201_CREATED,
    summary="Crear un plan",
)
def crear_plan(datos: PlanCreate, session: SessionDep):
    """Registra un plan nuevo; el nombre no puede repetirse."""
    validar_nombre_unico(datos.nombre, session)
    plan = Plan.model_validate(datos)
    session.add(plan)
    session.commit()
    session.refresh(plan)
    return plan


@router.put("/{plan_id}", response_model=PlanPublic, summary="Reemplazar un plan")
def actualizar_plan(plan_id: int, datos: PlanCreate, session: SessionDep):
    """Reemplaza todos los datos de un plan existente."""
    plan = obtener_plan_o_404(plan_id, session)
    validar_nombre_unico(datos.nombre, session, plan_id)
    plan.sqlmodel_update(datos.model_dump())
    session.add(plan)
    session.commit()
    session.refresh(plan)
    return plan


@router.delete(
    "/{plan_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Eliminar un plan",
)
def eliminar_plan(plan_id: int, session: SessionDep) -> None:
    """Elimina un plan, siempre que no tenga inscripciones asociadas."""
    plan = obtener_plan_o_404(plan_id, session)
    if plan.inscripciones:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede eliminar un plan que tiene inscripciones registradas",
        )
    session.delete(plan)
    session.commit()