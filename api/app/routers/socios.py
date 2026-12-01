"""Endpoints del recurso socios."""

from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import Inscripcion, InscripcionPublic, Socio, SocioCreate, SocioPublic

router = APIRouter(prefix="/socios", tags=["Socios"])


def obtener_socio_o_404(socio_id: int, session: Session) -> Socio:
    """Busca un socio por id o responde 404 si no existe."""
    socio = session.get(Socio, socio_id)
    if socio is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe el socio con id {socio_id}",
        )
    return socio


def validar_documento_unico(
    documento: str, session: Session, socio_id: int | None = None
) -> None:
    """Responde 409 si otro socio ya usa el mismo documento."""
    consulta = select(Socio).where(Socio.documento == documento)
    if socio_id is not None:
        consulta = consulta.where(Socio.id != socio_id)
    if session.exec(consulta).first() is not None:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail=f"Ya existe un socio con el documento {documento}",
        )


@router.get("", response_model=list[SocioPublic], summary="Listar socios")
def listar_socios(
    session: SessionDep,
    offset: Annotated[int, Query(ge=0)] = 0,
    limit: Annotated[int, Query(ge=1, le=100)] = 20,
):
    """Devuelve los socios de forma paginada."""
    return session.exec(select(Socio).offset(offset).limit(limit)).all()


@router.get("/{socio_id}", response_model=SocioPublic, summary="Consultar un socio")
def consultar_socio(socio_id: int, session: SessionDep):
    """Devuelve un socio por su id."""
    return obtener_socio_o_404(socio_id, session)


@router.get(
    "/{socio_id}/inscripciones",
    response_model=list[InscripcionPublic],
    summary="Historial de inscripciones de un socio",
)
def listar_inscripciones_de_socio(socio_id: int, session: SessionDep):
    """Devuelve todas las inscripciones que ha tenido un socio."""
    obtener_socio_o_404(socio_id, session)
    return session.exec(
        select(Inscripcion).where(Inscripcion.socio_id == socio_id)
    ).all()


@router.post(
    "",
    response_model=SocioPublic,
    status_code=status.HTTP_201_CREATED,
    summary="Crear un socio",
)
def crear_socio(datos: SocioCreate, session: SessionDep):
    """Registra un socio nuevo; el documento no puede repetirse."""
    validar_documento_unico(datos.documento, session)
    socio = Socio.model_validate(datos)
    session.add(socio)
    session.commit()
    session.refresh(socio)
    return socio


@router.put("/{socio_id}", response_model=SocioPublic, summary="Reemplazar un socio")
def actualizar_socio(socio_id: int, datos: SocioCreate, session: SessionDep):
    """Reemplaza todos los datos de un socio existente."""
    socio = obtener_socio_o_404(socio_id, session)
    validar_documento_unico(datos.documento, session, socio_id)
    socio.sqlmodel_update(datos.model_dump())
    session.add(socio)
    session.commit()
    session.refresh(socio)
    return socio


@router.delete(
    "/{socio_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Eliminar un socio",
)
def eliminar_socio(socio_id: int, session: SessionDep) -> None:
    """Elimina un socio, siempre que no tenga inscripciones asociadas."""
    socio = obtener_socio_o_404(socio_id, session)
    if socio.inscripciones:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede eliminar un socio que tiene inscripciones registradas",
        )
    session.delete(socio)
    session.commit()