# Seguros BPO v3 - Arquitectura de Microservicios

## Servicios
- `eureka-server` (8761): Descubrimiento de servicios.
- `api-gateway` (8090): Punto de entrada unificado (`/auth/**`, `/asegurado/**`, `/liquidador/**`, `/analista/**`).
- `auth-service` (8081): Autenticación, gestión unificada de usuarios y asegurados, creación de usuarios internos por ADMIN y flujo de autorización de asegurados.
- `liquidador-service` (8084): Gestión de siniestros y documentos solicitados.
- `analista-service` (8085): Panel de control del analista, reasignación de siniestros y aprobación/rechazo de registros de asegurados.

## Ejecución
```bash
docker compose up --build
```
