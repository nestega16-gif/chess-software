# game-service: API HTTP y códigos de respuesta

Todas las respuestas son texto plano (UTF-8). La partida se devuelve en PGN (solo jugadas en SAN)
y la posición en FEN. El `{id}` de la partida es el matchId.

| Método y ruta | Cuerpo de la petición | Éxito | Errores |
|---|---|---|---|
| `PUT /games/{id}` | (vacío) | **201** sin cuerpo: partida creada en la posición inicial | **409** `game already exists` (activa o terminada) |
| `POST /games/{id}/moves` | `{"move":"e7e8q","color":"w"}` | **200** con `active`, `checkmate` o `stalemate` | **400** cuerpo mal formado · **404** `game not found` · **422** `illegal move` |
| `POST /games/{id}/finish` | (vacío) | **200** con el PGN archivado (idempotente: repetirlo devuelve lo mismo) | **404** `game not found` |
| `GET /games/{id}` | | **200** con el PGN (activa o terminada) | **404** `game not found` |
| `GET /games` | | **200** una línea por partida, `id<TAB>pgn`, ordenadas por id (vacío si no hay) | |
| `GET /games/{id}/position` | | **200** con el FEN | **404** `active game not found` (no existe o ya terminó) |

## Detalle de los códigos

- **200 OK**: la operación se hizo; el cuerpo trae el resultado.
- **201 Created**: `PUT` ha creado la partida.
- **400 Bad Request**: el cuerpo de `POST /moves` no es JSON, le falta `move` o `color`,
  `move` no tiene la forma `e2e4`/`e7e8q` (promoción `q`, `r`, `b` o `n`) o `color` no es `w` ni `b`.
  El cuerpo de la respuesta explica qué campo falla.
- **404 Not Found**: no hay partida con ese id (para `/position`, tampoco si ya terminó).
- **409 Conflict**: ya existe una partida con ese id, activa o terminada.
- **422 Unprocessable Content**: el cuerpo está bien formado pero la jugada no es legal
  o no es el turno de ese color.

## Notas

- Si una jugada da jaque mate o ahogado, la partida se archiva en ese momento:
  deja de tener `/position`, pero `GET /games/{id}` y `POST /finish` siguen devolviendo su PGN.
