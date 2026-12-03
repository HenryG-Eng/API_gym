"""Endpoints del recurso inscripciones."""

from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import MetodoPago
from app.models import (
    Inscripcion,
    InscripcionCreate,
    InscripcionPublic,
    Plan,
    Socio,
)

router = APIRouter(prefix="/inscripciones", tags=["Inscripciones"])


def obtener_inscripcion_o_404(inscripcion_id: int, session: Session) -> Inscripcion:
    """Busca una inscripción por id o responde 404 si no existe."""
    inscripcion = session.get(Inscripcion, inscripcion_id)
    if inscripcion is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe la inscripción con id {inscripcion_id}",
        )
    return inscripcion


def validar_reglas(
    datos: InscripcionCreate, session: Session, inscripcion_id: int | None = None
) -> None:
    """Aplica las reglas de negocio de una inscripción.

    - 404 si el socio o el plan no existen.
    - 422 si la fecha de fin es anterior a la de inicio.
    - 409 si el socio o el plan están inactivos, o si el socio ya tiene
      una inscripción activa en ese mismo plan.
    """
    socio = session.get(Socio, datos.socio_id)
    if socio is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe el socio con id {datos.socio_id}",
        )
    plan = session.get(Plan, datos.plan_id)
    if plan is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe el plan con id {datos.plan_id}",
        )
    if datos.fecha_fin < datos.fecha_inicio:
        raise HTTPException(
            status_code=422,
            detail="La fecha de fin no puede ser anterior a la fecha de inicio",
        )
    if datos.activa:
        if not socio.activo:
            raise HTTPException(
                status_code=status.HTTP_409_CONFLICT,
                detail="El socio está inactivo y no puede tener inscripciones activas",
            )
        if not plan.activo:
            raise HTTPException(
                status_code=status.HTTP_409_CONFLICT,
                detail="El plan está inactivo y no admite nuevas inscripciones",
            )
        consulta = select(Inscripcion).where(
            Inscripcion.socio_id == datos.socio_id,
            Inscripcion.plan_id == datos.plan_id,
            Inscripcion.activa == True,  # noqa: E712
        )
        if inscripcion_id is not None:
            consulta = consulta.where(Inscripcion.id != inscripcion_id)
        if session.exec(consulta).first() is not None:
            raise HTTPException(
                status_code=status.HTTP_409_CONFLICT,
                detail="El socio ya tiene una inscripción activa en este plan",
            )


@router.get("", response_model=list[InscripcionPublic], summary="Listar y filtrar inscripciones")
def listar_inscripciones(
    session: SessionDep,
    activa: bool | None = None,
    plan_id: int | None = None,
    metodo_pago: MetodoPago | None = None,
    offset: Annotated[int, Query(ge=0)] = 0,
    limit: Annotated[int, Query(ge=1, le=100)] = 20,
):
    """Devuelve las inscripciones; permite filtrar por estado y por plan."""
    consulta = select(Inscripcion)
    if activa is not None:
        consulta = consulta.where(Inscripcion.activa == activa)
    if plan_id is not None:
        consulta = consulta.where(Inscripcion.plan_id == plan_id)
    if metodo_pago is not None:
       consulta = consulta.where(Inscripcion.metodo_pago == metodo_pago)
    return session.exec(consulta.offset(offset).limit(limit)).all()


@router.get(
    "/{inscripcion_id}",
    response_model=InscripcionPublic,
    summary="Consultar una inscripción",
)
def consultar_inscripcion(inscripcion_id: int, session: SessionDep):
    """Devuelve una inscripción por su id."""
    return obtener_inscripcion_o_404(inscripcion_id, session)


@router.post(
    "",
    response_model=InscripcionPublic,
    status_code=status.HTTP_201_CREATED,
    summary="Crear una inscripción",
)
def crear_inscripcion(datos: InscripcionCreate, session: SessionDep):
    """Inscribe a un socio existente en un plan existente."""
    validar_reglas(datos, session)
    inscripcion = Inscripcion.model_validate(datos)
    session.add(inscripcion)
    session.commit()
    session.refresh(inscripcion)
    return inscripcion


@router.put(
    "/{inscripcion_id}",
    response_model=InscripcionPublic,
    summary="Reemplazar una inscripción",
)
def actualizar_inscripcion(
    inscripcion_id: int, datos: InscripcionCreate, session: SessionDep
):
    """Reemplaza todos los datos de una inscripción existente."""
    inscripcion = obtener_inscripcion_o_404(inscripcion_id, session)
    validar_reglas(datos, session, inscripcion_id)
    inscripcion.sqlmodel_update(datos.model_dump())
    session.add(inscripcion)
    session.commit()
    session.refresh(inscripcion)
    return inscripcion


@router.delete(
    "/{inscripcion_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Eliminar una inscripción",
)
def eliminar_inscripcion(inscripcion_id: int, session: SessionDep) -> None:
    """Elimina una inscripción por su id."""
    inscripcion = obtener_inscripcion_o_404(inscripcion_id, session)
    session.delete(inscripcion)
    session.commit()