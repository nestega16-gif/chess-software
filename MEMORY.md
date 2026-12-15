# MEMORY.md

## Estado actual
- Modelo en `architecture/model`: `Board` (record `Map<Square, Piece>`), `Piece(PieceType, Color)`, `Square(File, Rank)`.
- `Board.initialMap()` crea las piezas con `Piece.from("R")` (mayúscula = blanca, minúscula = negra, notación FEN).
- `Board.towards(from, to)` devuelve la siguiente casilla hacia `to` (paso de -1/0/+1 en columna y fila, con `getValue()`).

## Pendiente / errores a evitar
- `Board.isPathClear` aún no comprueba si las casillas intermedias están ocupadas: siempre devuelve `true`.
- `File.getValue()` empieza en 1: para indexar `File.values()` hay que restar 1.
