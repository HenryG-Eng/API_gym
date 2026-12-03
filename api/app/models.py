"""Modelos de tabla y esquemas de entrada y salida de la API del gimnasio."""

from datetime import date
from enum import Enum
import re

from pydantic import field_validator
from sqlmodel import Field, Relationship, SQLModel


class MetodoPago(str, Enum):
    """Formas de pago aceptadas por el gimnasio."""

    EFECTIVO = "efectivo"
    TARJETA = "tarjeta"
    TRANSFERENCIA = "transferencia"


# ---------- SOCIO ----------
class SocioBase(SQLModel):
    """Atributos comunes de un socio."""

    nombre: str = Field(min_length=2, max_length=100)
    documento: str = Field(min_length=5, max_length=20, unique=True, index=True)
    email: str = Field(min_length=5, max_length=120)
    telefono: str = Field(min_length=7, max_length=15)
    activo: bool = True

    @field_validator("email")
    @classmethod
    def validar_email(cls, valor: str) -> str:
        """Verifica que el email tenga un formato básico válido."""
        if not re.fullmatch(r"[^@\s]+@[^@\s]+\.[^@\s]+", valor):
            raise ValueError("El email no tiene un formato válido")
        return valor

class Socio(SocioBase, table=True):
    """Tabla de socios."""

    id: int | None = Field(default=None, primary_key=True)
    inscripciones: list["Inscripcion"] = Relationship(back_populates="socio")


class SocioCreate(SocioBase):
    """Datos que el cliente envía para crear o reemplazar un socio."""


class SocioPublic(SocioBase):
    """Datos de un socio que la API devuelve al cliente."""

    id: int


# ---------- PLAN ----------
class PlanBase(SQLModel):
    """Atributos comunes de un plan de membresía."""

    nombre: str = Field(min_length=2, max_length=60, unique=True, index=True)
    descripcion: str = Field(min_length=5, max_length=200)
    precio: int = Field(gt=0, le=10_000_000)  # en COP
    duracion_dias: int = Field(ge=1, le=730)
    activo: bool = True


class Plan(PlanBase, table=True):
    """Tabla de planes."""

    id: int | None = Field(default=None, primary_key=True)
    inscripciones: list["Inscripcion"] = Relationship(back_populates="plan")


class PlanCreate(PlanBase):
    """Datos que el cliente envía para crear o reemplazar un plan."""


class PlanPublic(PlanBase):
    """Datos de un plan que la API devuelve al cliente."""

    id: int


# ---------- INSCRIPCIÓN ----------
class InscripcionBase(SQLModel):
    """Atributos comunes de una inscripción."""

    fecha_inicio: date = Field(ge=date(2020, 1, 1))
    fecha_fin: date = Field(ge=date(2020, 1, 1))
    monto_pagado: int = Field(ge=0, le=10_000_000)  # en COP
    metodo_pago: MetodoPago
    activa: bool = True
    socio_id: int = Field(foreign_key="socio.id", gt=0)
    plan_id: int = Field(foreign_key="plan.id", gt=0)


class Inscripcion(InscripcionBase, table=True):
    """Tabla de inscripciones: une a un socio con un plan."""

    id: int | None = Field(default=None, primary_key=True)
    socio: Socio | None = Relationship(back_populates="inscripciones")
    plan: Plan | None = Relationship(back_populates="inscripciones")


class InscripcionCreate(InscripcionBase):
    """Datos que el cliente envía para crear o reemplazar una inscripción."""


class InscripcionPublic(InscripcionBase):
    """Datos de una inscripción que la API devuelve al cliente."""

    id: int