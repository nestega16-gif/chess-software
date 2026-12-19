# MEMORY.md

## Estado actual
- Modelo en `architecture/model`: `Board` (record `Map<Square, Piece>`), `Piece(PieceType, Color)`, `Square(File, Rank)`.
- `Board.initialMap()` crea las piezas con `Piece.from("R")` (mayúscula = blanca, minúscula = negra, notación FEN).
- `Board.towards(from, to)` devuelve la siguiente casilla hacia `to` (paso de -1/0/+1 en columna y fila, con `getValue()`).

- Promoción: el `Input` de `MovePieceUseCase` lleva `Optional<PromotionPiece>` (no va en `Move`). `PromotionPiece` (modelo) solo tiene Rook/Queen/Knight/Bishop: peón y rey no se pueden representar (parse, don't validate). La operación rechaza (`Optional.empty()`) un peón que llega a la última fila sin pieza; si llega una pieza en un movimiento que no es promoción, se ignora (decisión de Néstor: mejor que dar error).
- game-service: el id de partida es el matchId. `Game.moves()` guarda `PlayedMove(Move, Optional<PromotionPiece>)` (fuente única de verdad). Puertos en `architecture/ports`: `ActiveGameRepository` (id→Game), `FinishedGameRepository` (id→PGN) y `GameSerializer`. Casos de uso en `architecture/usecases` implementando `UseCase<I,O>`: `CreateInitialGameUseCase`, `MovePieceUseCase` (busca la partida, llama a `domain/MoveExecutor` y guarda; devuelve `MovePieceResult` sellado: Played/GameNotFound/NotYourTurn/IllegalMove), `FinishGameUseCase` (saca de activas y archiva el PGN). Adaptadores en memoria en `Infrastructure/persistence`. `MoveValidator(position, promotionPiece)` valida (incluye `ExistsPromotionPieceWhilePromotingRule`); `new MoveExecutor(game).execute(playedMove)` solo aplica la jugada (enroque, al paso, promoción) y devuelve el `Game` siguiente. `MovePieceUseCase` valida, ejecuta y guarda. Las decisiones de diseño se debaten con Néstor antes de programar.

## Pendiente / errores a evitar
- Tests del modelo en `src/test/java/software/ulpgc/chess/architecture/model` (mismo paquete que el código, para acceder a `initialBoard()`/`initialState()`). No comprueban entradas nulas ni inválidas: el modelo no las gestiona.
- Fallan 22 tests por errores del modelo:
  - `Board.move/with/without` modifican el mapa recibido (el inicial es inmutable, así que lanzan `UnsupportedOperationException`). Deben trabajar sobre una copia.
  - `Board.towards` llama a `Square.of(file, rank)` con valores 1-based, pero `of` espera `(rankIndex, fileIndex)` 0-based, así que `isPathClear` se sale del tablero o entra en bucle.
  - `Game.initialGame()` crea `moves` a `null` (debería ser una lista vacía) y `State.initialState()` pone `fullmoveNumber` a 0 (en FEN es 1).
- `File.getValue()` empieza en 1: para indexar `File.values()` hay que restar 1.
