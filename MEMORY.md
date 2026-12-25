# MEMORY.md

## Estado actual
- Modelo en `architecture/model`: `Board` (record `Map<Square, Piece>`), `Piece(PieceType, Color)`, `Square(File, Rank)`.
- `Board.initialMap()` crea las piezas con `Piece.from("R")` (mayúscula = blanca, minúscula = negra, notación FEN).
- `Board.towards(from, to)` devuelve la siguiente casilla hacia `to` (paso de -1/0/+1 en columna y fila, con `getValue()`).

- Promoción: el `Input` de `MovePieceUseCase` lleva `Optional<PromotionPiece>` (no va en `Move`). `PromotionPiece` (modelo) solo tiene Rook/Queen/Knight/Bishop: peón y rey no se pueden representar (parse, don't validate). La operación rechaza (`Optional.empty()`) un peón que llega a la última fila sin pieza; si llega una pieza en un movimiento que no es promoción, se ignora (decisión de Néstor: mejor que dar error).
- game-service: el id de partida es el matchId. `Game.moves()` guarda `PlayedMove(Move, Optional<PromotionPiece>)` (fuente única de verdad). Puertos en `architecture/ports`: `GameRepository` (id→Game), `FinishedGameRepository` (id→PGN) y `GameSerializer`. Casos de uso en `architecture/usecases` implementando `UseCase<I,O>`: `CreateInitialGameUseCase`, `MovePieceUseCase` (busca la partida, llama a `domain/MoveExecutor` y guarda; devuelve `MovePieceResult` sellado: Played/GameFinished(game, Ending CHECKMATE|STALEMATE)/GameNotFound/IllegalMove; si quien pide no tiene el turno → IllegalMove; si la jugada acaba la partida, la guarda en activas y devuelve GameFinished; quien llama (adaptador HTTP) debe invocar `FinishGameUseCase` para archivarla), `FinishGameUseCase` (saca de activas y archiva el PGN). Adaptadores en memoria en `Infrastructure/persistence`. `MoveValidator(position, promotionPiece)` valida (incluye `ExistsPromotionPieceWhilePromotingRule`); `new MoveExecutor(game).execute(playedMove)` solo aplica la jugada (enroque, al paso, promoción) y devuelve el `Game` siguiente. `MovePieceUseCase` valida, ejecuta y guarda. Las decisiones de diseño se debaten con Néstor antes de programar.
- `Infrastructure/adapters/PgnGameSerializer implements GameSerializer`: movetext PGN en SAN (`1.e4 e5 2.Nf3`), sin cabeceras ni resultado; rehace la partida con `MoveExecutor` y usa `MoveValidator` (desambiguación), `CheckDetector` (+) y `CheckmateDetector` (#). Test de aceptación: la partida inmortal.

- HTTP (Javalin 7.3.0, handlers en `Infrastructure/http`, `Main` único punto de composición): `PUT /games/{id}` crear, `POST /games/{id}/moves` mover (si devuelve GameFinished llama a FinishGame), `POST /games/{id}/finish` finalizar, `GET /games` (id→PGN de activas y terminadas), `GET /games/{id}` (PGN), `GET /games/{id}/position` (FEN, solo activas). Consultas: `ShowGameUseCase`, `ShowAllGamesUseCase` (input `Void`), `ShowPositionUseCase`. Handlers aún vacíos; repositorios en memoria hasta la kata 6.

## Pendiente / errores a evitar
- Tests del modelo en `game-service/src/test/java/software` (mismo paquete que el código, para acceder a `initialBoard()`/`initialState()`). No comprueban entradas nulas ni inválidas: el modelo no las gestiona.
- Fallan 22 tests por errores del modelo:
  - `Board.move/with/without` modifican el mapa recibido (el inicial es inmutable, así que lanzan `UnsupportedOperationException`). Deben trabajar sobre una copia.
  - `Board.towards` llama a `Square.of(file, rank)` con valores 1-based, pero `of` espera `(rankIndex, fileIndex)` 0-based, así que `isPathClear` se sale del tablero o entra en bucle.
  - `Game.initialGame()` crea `moves` a `null` (debería ser una lista vacía) y `State.initialState()` pone `fullmoveNumber` a 0 (en FEN es 1).
- `File.getValue()` empieza en 1: para indexar `File.values()` hay que restar 1.

## Paquete http (19-dic, pendiente de revisión de Néstor)
- Contrato en `game-service/docs`. Respuestas en texto plano: partida en PGN, posición en FEN; `GET /games` = `id<TAB>pgn` por línea.
- `POST /games/{id}/moves` recibe JSON `{"move":"e7e8q","color":"w"}`; `MoveDeserializer` (http) lo parsea con Gson (solo para la entrada) y lanza IllegalArgumentException → 400 en un único `config.routes.exception` de Main.
- Responde `active|checkmate|stalemate`; ante GameFinished el handler llama a FinishGameUseCase. 404 no existe, 422 ilegal o fuera de turno.
- `POST /finish` idempotente: FinishGame y, si no estaba activa, ShowGame.
- FEN: `Infrastructure/adapters/FenPositionSerializer` (+ FenBoardSerializer, FenStateSerializer), sin interfaz, reutilizados de `disabled/`.
- `Main.init` es package-private para el test extremo a extremo `GameApiTest` (Javalin en puerto 0 + HttpClient).
- (20-dic, decisión de Néstor) Los casos de uso NO serializan: FinishedGameRepository guarda `Game` (id → Game); FinishGame/ShowGame/ShowAllGames devuelven Game; los handlers serializan con `GameSerializer` (interfaz en `Infrastructure/adapters`). En la kata 6 el repo persistente tendrá que reconstruir el Game al leer.
- (21-dic, Néstor) Un solo puerto `GameRepository` (find, findAsString, findAll, findAllAsString, add = putIfAbsent, update = sobrescribe, remove). Main crea dos instancias de `InMemoryGameRepository(GameSerializer)`: activas y terminadas. Los casos de uso siguen usando solo los métodos que devuelven Game.
- (21-dic, Néstor) Las terminadas se guardan como texto PGN para ahorrar: `InMemoryFinishedGameRepository(GameSerializer, GameDeserializer)` serializa al guardar y deserializa con `PgnGameDeserializer` (rejuega la SAN) al leer. Regla: los casos de uso trabajan SIEMPRE con Game, nunca con String. Las activas usan `InMemoryGameRepository` (guarda Game).
- (21-dic) Proyecto multimódulo Maven: pom padre `chess-core` (packaging pom, versiones en `dependencyManagement`) y módulo `game-service/` (código en `software.ulpgc.chess`, docs en `game-service/docs`). Próximo módulo: match-service. `out/` ya no está versionado (.gitignore corregido: `*.class`, `*.jar`, `out/`, `.idea/httpRequests/`).
- (25-dic, Néstor) `domain/SpecialEndingDetector(game)`: `isThreefoldRepetition` (rejuega `game.moves()` desde la posición inicial), `isFiftyMoveRule` (100 medias jugadas en `halfmoveClock`, no 50) e `isInsufficientMaterial`. `Ending` añade THREEFOLD_REPETITION, FIFTY_MOVE_RULE e INSUFFICIENT_MATERIAL; `POST /moves` los devuelve en minúsculas. Son automáticos, sin reclamación. Mate y ahogado se comprueban antes.
- (25-dic, Néstor) `NotInCheckRule` mira el jaque sobre la posición que da `MoveExecutor` (antes `position.after`, que en la captura al paso no retiraba el peón). Por eso en `MoveValidator` va DESPUÉS de `PieceMovementRule`: `MoveExecutor` supone que el movimiento es válido. No cambiar ese orden.
