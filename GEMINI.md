# Reglas del proyecto — Biblioteca SDD

## Stack obligatorio
- Backend: Java 21, Spring Boot, Maven, PostgreSQL (vía Docker)
- Frontend: Angular 22, TypeScript
- Testing: JUnit 5, Mockito, PIT (mutation testing), Playwright (E2E)
- Calidad: SonarQube (vía Docker)

## Dominio: Biblioteca (`Book`)
- Atributos: `id`, `isbn` (único), `title`, `author`, `publicationYear`, `status` (`AVAILABLE` | `LOANED`).
- Validaciones obligatorias:
  - `isbn` obligatorio, formato válido y único en base de datos.
  - `title` y `author` obligatorios (no vacíos).
  - `publicationYear` no puede ser mayor al año actual.
- Reglas de negocio no triviales:
  - No se puede eliminar (`DELETE`) un libro cuyo estado sea `LOANED`.
  - No se puede volver a prestar un libro cuyo estado sea `LOANED`.

## Convenciones
- Documentación, specs, ADR y bitácora: **español**.
- Código, nombres de clases, métodos, endpoints y commits: **inglés**.
- Trabajar siempre de forma incremental: plan -> implementar -> compilar -> testear.
- No introducir secretos ni API keys en el repositorio.