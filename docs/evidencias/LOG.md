# Bitácora — Biblioteca SDD

## Entorno (Ubuntu 26.04 LTS en VirtualBox)
- **Git:** 2.53.0
- **Java:** OpenJDK 21.0.13.1
- **Maven:** 3.9.12
- **Node.js:** v24.24.0 (via nvm)
- **Angular CLI:** 22.3.2
- **Docker Engine:** 29.10.2 (sin sudo)

## Flujo de trabajo y agente
- **Host:** Gemini Web (tutor y revisor)
- **VM:** Gemini CLI 0.74.1 (agente con acceso al repositorio y terminal)

## Dominio elegido
- **Aplicación:** Biblioteca (`Libro` / `Book`)
- **Atributos:** `id`, `isbn` (único), `titulo`, `autor`, `anioPublicacion`, `estado` (`DISPONIBLE` | `PRESTADO`)
- **Reglas clave:** `isbn` único y válido, `anioPublicacion` no futuro, no se puede eliminar ni volver a prestar un libro en estado `PRESTADO`.
- **Idioma:** Español para docs/specs/ADR; inglés para código.

## Hitos
- **Paso 0.4:** Repositorio inicializado en `main` (`7ccfae0`).