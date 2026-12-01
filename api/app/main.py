"""Punto de entrada de la API del gimnasio."""

from collections.abc import AsyncGenerator
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.database import crear_tablas
from app.routers import inscripciones, planes, socios


@asynccontextmanager
async def lifespan(_: FastAPI) -> AsyncGenerator[None, None]:
    """Prepara la base de datos antes de recibir peticiones."""
    crear_tablas()
    yield


app = FastAPI(
    title="API Gimnasio",
    description="API REST para gestionar socios, planes de membresía e inscripciones.",
    version="1.0.0",
    lifespan=lifespan,
)

app.include_router(socios.router)
app.include_router(planes.router)
app.include_router(inscripciones.router)