# API Gimnasio

API REST con FastAPI y cliente de consola en Java (MVC) para administrar los socios de un gimnasio, sus planes de membresía y las inscripciones.

**Autor:** Henry Samuel Garrido Medina

## Problema que resuelve

Un gimnasio necesita registrar a sus socios, los planes que vende y qué socio está inscrito en cuál plan, con qué fechas y con qué pago. La API centraliza los datos y evita registros duplicados; el cliente Java permite operarlos desde un menú.

## Modelos

| Modelo | Atributos |
|---|---|
| Socio | nombre, documento (único), email, telefono, activo |
| Plan | nombre (único), descripcion, precio (COP), duracion_dias, activo |
| Inscripcion | fecha_inicio, fecha_fin, monto_pagado, metodo_pago (efectivo, tarjeta, transferencia), activa, socio_id, plan_id |

Relaciones: Socio 1:N Inscripcion y Plan 1:N Inscripcion.

## Requisitos

- Python 3.11 o superior
- JDK 17 o superior
- Maven 3.9 o superior
- Git

## Instalación y ejecución de la API

```bash
cd api
python -m venv .venv
# Windows (PowerShell)
.venv\Scripts\Activate.ps1
# Linux o macOS
source .venv/bin/activate

pip install -r requirements.txt
fastapi dev app/main.py
```

La documentación interactiva (Swagger) queda en http://127.0.0.1:8000/docs

## Ejecución del cliente Java

Con la API encendida, en otra terminal:

```bash
cd cliente
mvn compile exec:java
```

## Endpoints

| Método | Ruta | Descripción | Éxito | Errores |
|---|---|---|---|---|
| GET | /socios | Listar socios | 200 | 422 |
| GET | /socios/{id} | Consultar un socio | 200 | 404 |
| GET | /socios/{id}/inscripciones | Historial de inscripciones de un socio | 200 | 404 |
| POST | /socios | Crear un socio | 201 | 409, 422 |
| PUT | /socios/{id} | Reemplazar un socio | 200 | 404, 409, 422 |
| DELETE | /socios/{id} | Eliminar un socio sin inscripciones | 204 | 404, 409 |
| GET | /planes | Listar planes | 200 | 422 |
| GET | /planes/{id} | Consultar un plan | 200 | 404 |
| POST | /planes | Crear un plan | 201 | 409, 422 |
| PUT | /planes/{id} | Reemplazar un plan | 200 | 404, 409, 422 |
| DELETE | /planes/{id} | Eliminar un plan sin inscripciones | 204 | 404, 409 |
| GET | /inscripciones?activa=true&plan_id=1 | Listar y filtrar inscripciones | 200 | 422 |
| GET | /inscripciones/{id} | Consultar una inscripción | 200 | 404 |
| POST | /inscripciones | Crear una inscripción | 201 | 404, 409, 422 |
| PUT | /inscripciones/{id} | Reemplazar una inscripción | 200 | 404, 409, 422 |
| DELETE | /inscripciones/{id} | Eliminar una inscripción | 204 | 404 |

## Reglas de negocio

- El documento del socio y el nombre del plan no pueden repetirse (409).
- Un socio no puede tener dos inscripciones activas en el mismo plan (409).
- No se crean inscripciones activas para socios o planes inactivos (409).
- La fecha de fin no puede ser anterior a la de inicio (422).
- No se elimina un socio ni un plan que tengan inscripciones (409).

## Estructura

```
api/       API FastAPI (app/, requirements.txt)
cliente/   Cliente Java con Maven (model, view, controller, repository)
docs/      Diagramas del modelo de datos y de clases
```

## Arquitectura del cliente

- **model:** clases que representan los datos de la API (encapsulamiento).
- **view:** única clase con `System.out` y `Scanner`.
- **controller:** coordina vista y repositorios; recibe dependencias por el constructor.
- **repository:** `CrudRepository<T>` (interfaz genérica), `ApiCrudRepository<T>` (CRUD reutilizable) y un repositorio por modelo que hereda de ella.
