# match-service: API HTTP y códigos de respuesta

Salas y partidas. La posición del tablero y las jugadas están en game-service: el frontend las pide allí
con el mismo id (`GET /games/{id}/position` y `GET /games/{id}`).

- **Puerto:** 8081.
- **Dirección de game-service:** variable de entorno `GAME_SERVICE_URL` (por defecto `http://localhost:8080`).
- La partida lleva **el mismo id que la sala** de la que sale.
- Los cuerpos de las peticiones y los listados son JSON (UTF-8). Los ids y los mensajes de error son texto plano.

## Salas

| Método y ruta | Cuerpo de la petición | Éxito | Errores |
|---|---|---|---|
| `POST /rooms` | `{"player":"ana","minutes":5,"visibility":"public"}` (o `private`) | **201** con el id de la sala | **400** |
| `GET /rooms` | | **200** con las salas públicas: `[{"id":"…","host":"ana","minutes":5}]` | |
| `POST /rooms/{id}/join` | `{"player":"luis"}` | **200** con el id de la partida: empieza y la sala desaparece | **400** · **404** `room not found` · **409** el anfitrión no puede unirse a su sala · **502** |
| `POST /rooms/{id}/leave` | `{"player":"ana"}` | **204**: el anfitrión cierra la sala | **400** · **403** no es el anfitrión · **404** `room not found` |

El anfitrión lleva blancas. A una sala privada se entra con su id, que no sale en el listado.

Para saber si ya ha entrado un rival, el anfitrión consulta `GET /matches/{id}` con el id de su sala:
responde 404 hasta que empieza la partida.

## Partidas

| Método y ruta | Cuerpo de la petición | Éxito | Errores |
|---|---|---|---|
| `GET /matches/{id}` | | **200** con la partida (ver abajo) | **404** |
| `POST /matches/{id}/moves` | `{"player":"ana","move":"e2e4"}` (promoción: `e7e8q`) | **200** con la partida actualizada | **400** · **403** · **404** · **409** `match already finished` u `out of time` · **422** `illegal move` · **502** |
| `POST /matches/{id}/resign` | `{"player":"ana"}` | **204**: gana el rival | **400** · **403** · **404** · **409** ya terminada · **502** |
| `POST /matches/{id}/agreement/offer` | `{"player":"ana"}` | **204**: ofrece tablas | **400** · **403** · **404** · **409** ya terminada o ya hay una oferta |
| `POST /matches/{id}/agreement/accept` | `{"player":"luis"}` | **204**: tablas | **400** · **403** · **404** · **409** ya terminada o no hay oferta del rival · **502** |
| `POST /matches/{id}/agreement/decline` | `{"player":"luis"}` | **204**: la partida sigue | **400** · **403** · **404** · **409** ya terminada o no hay oferta del rival |
| `POST /matches/{id}/timeout` | (vacío) | **204**: pierde quien tenía el turno | **404** · **409** ya terminada o aún queda tiempo · **502** |

### La partida en JSON

```json
{
  "id": "fe2c89dc-0291-46cc-9c85-cc6752198941",
  "start": "2026-12-26T17:33:07.376Z",
  "whitePlayer": "ana",
  "blackPlayer": "luis",
  "clock": {
    "whiteMillis": 299814,
    "blackMillis": 299937,
    "activeColor": "w",
    "startOfTurn": "2026-12-26T17:33:07.624Z",
    "serverTime": "2026-12-26T17:33:07.664Z"
  },
  "agreementOffer": null,
  "outcome": {"termination": "checkmate", "winner": "b"}
}
```

- Los colores son `w` y `b`, como en game-service.
- `clock`: el tiempo que le quedaba a cada uno **al empezar el turno**. A quien tiene el turno le queda
  `millis - (serverTime - startOfTurn)`. Se usa `serverTime` para no depender del reloj del navegador.
- `agreementOffer`: color de quien ofrece tablas, o `null`. Caduca si el rival mueve sin contestar.
- `outcome`: `null` mientras se juega. `termination` es `checkmate`, `timeout`, `resignation`, `agreement`, `stalemate`,
  `threefold_repetition`, `fifty_move_rule` o `insufficient_material`. `winner` es `null` si son tablas.

## Detalle de los códigos

- **400 Bad Request**: el cuerpo no es JSON o le falta un campo; la respuesta dice cuál.
- **403 Forbidden**: ese jugador no puede hacerlo (no juega en la partida o no es el anfitrión).
- **404 Not Found**: `room not found` o `match not found`.
- **409 Conflict**: la petición es correcta, pero no en el estado actual de la sala o la partida.
- **422 Unprocessable Content**: jugada ilegal, mal escrita o fuera de turno.
- **502 Bad Gateway**: game-service no responde o ha contestado algo inesperado. La partida queda como estaba en match-service.

## Límites conocidos

- Las salas y las partidas están en memoria: se pierden al reiniciar.
- No hay autenticación: se confía en el `player` que llega en el cuerpo.
- El fin por tiempo hay que reclamarlo con `/timeout`: si los dos jugadores se van, la partida queda abierta.
- Si game-service acepta una jugada pero su respuesta se pierde, los dos servicios quedan desincronizados en esa partida.
