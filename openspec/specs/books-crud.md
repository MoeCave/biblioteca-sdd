# Especificación: CRUD de Libros (`Book`)

## 1. Modelo de datos
Entidad: `Book`
- `id`: Long (autogenerado, PK)
- `isbn`: String (obligatorio, único en base de datos, formato ISBN-10 o ISBN-13 válido)
- `title`: String (obligatorio, no vacío, máx. 200 caracteres)
- `author`: String (obligatorio, no vacío, máx. 150 caracteres)
- `publicationYear`: Integer (obligatorio, no puede ser mayor al año actual)
- `status`: Enum (`AVAILABLE` | `LOANED`, por defecto `AVAILABLE` al crear)

## 2. Endpoints REST (`/api/books`)
- `GET /api/books` — Lista todos los libros (`200 OK`).
- `GET /api/books/{id}` — Obtiene un libro por ID (`200 OK` | `404 Not Found`).
- `POST /api/books` — Crea un nuevo libro (`201 Created` | `400 Bad Request` | `409 Conflict` si el ISBN ya existe).
- `PUT /api/books/{id}` — Actualiza datos de un libro existente (`200 OK` | `400 Bad Request` | `404 Not Found` | `409 Conflict` si el nuevo ISBN pertenece a otro libro).
- `DELETE /api/books/{id}` — Elimina un libro (`204 No Content` | `404 Not Found` | `409 Conflict` si está `LOANED`).
- `PATCH /api/books/{id}/loan` — Presta un libro (`AVAILABLE` → `LOANED`) (`200 OK` | `404 Not Found` | `409 Conflict` si ya está `LOANED`).
- `PATCH /api/books/{id}/return` — Devuelve un libro (`LOANED` → `AVAILABLE`) (`200 OK` | `404 Not Found` | `409 Conflict` si ya está `AVAILABLE`).

## 3. Reglas de negocio obligatorias
- **RN-01 (Unicidad de ISBN):** No pueden existir dos libros con el mismo `isbn`. Si ocurre, devolver `409 Conflict`.
- **RN-02 (Año de publicación válido):** `publicationYear` no puede ser posterior al año actual (`<= LocalDate.now().getYear()`). Si lo es, devolver `400 Bad Request`.
- **RN-03 (Borrado restringido):** No se puede eliminar un libro cuyo `status` sea `LOANED`. Debe devolverse `409 Conflict`.
- **RN-04 (Préstamo restringido):** No se puede prestar un libro cuyo `status` ya sea `LOANED`. Debe devolverse `409 Conflict`.
- **RN-05 (Devolución restringida):** No se puede devolver un libro cuyo `status` ya sea `AVAILABLE`. Debe devolverse `409 Conflict`.

## 4. Criterios de aceptación
- Crear un libro válido con `status` omitido lo guarda como `AVAILABLE`.
- Intentar crear o actualizar con un `isbn` duplicado devuelve `409 Conflict` con un mensaje descriptivo.
- Intentar crear o actualizar con un `publicationYear` futuro devuelve `400 Bad Request`.
- Intentar prestar un libro ya prestado o eliminar un libro prestado devuelve `409 Conflict` y no altera el estado en BD.
- El frontend en Angular debe permitir listar, crear, editar, prestar, devolver y eliminar libros mostrando los errores de negocio recibidos de la API.