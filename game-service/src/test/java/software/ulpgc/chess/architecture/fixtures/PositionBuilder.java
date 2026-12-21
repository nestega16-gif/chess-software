package software.ulpgc.chess.architecture.fixtures;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.state.CastlingRights;
import software.ulpgc.chess.architecture.model.state.EnPassantRights;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Construye posiciones para los tests (patrón Test Data Builder).
 * Por defecto: tablero vacío, mueven blancas, sin enroque ni captura al paso, relojes 0 y 1.
 */
public final class PositionBuilder {
    private final Map<Square, Piece> pieces = new HashMap<>();
    private Color activeColor = Color.White;
    private Optional<CastlingRights> castlingRights = Optional.empty();
    private Optional<EnPassantRights> enPassantRights = Optional.empty();
    private int halfmoveClock = 0;
    private int fullmoveNumber = 1;

    private PositionBuilder() {
    }

    public static PositionBuilder position() {
        return new PositionBuilder();
    }

    /** Coloca una pieza con su símbolo FEN: mayúscula = blanca, minúscula = negra. */
    public PositionBuilder with(String square, String fenSymbol) {
        pieces.put(Square.from(square), Piece.from(fenSymbol));
        return this;
    }

    public PositionBuilder blackToMove() {
        activeColor = Color.Black;
        return this;
    }

    public PositionBuilder castling(String fenSymbols) {
        castlingRights = Optional.of(CastlingRights.from(fenSymbols));
        return this;
    }

    public PositionBuilder enPassant(String square) {
        enPassantRights = Optional.of(new EnPassantRights(Square.from(square)));
        return this;
    }

    public PositionBuilder clocks(int halfmoveClock, int fullmoveNumber) {
        this.halfmoveClock = halfmoveClock;
        this.fullmoveNumber = fullmoveNumber;
        return this;
    }

    public Position build() {
        return new Position(
                new Board(Map.copyOf(pieces)),
                new State(activeColor, castlingRights, enPassantRights, halfmoveClock, fullmoveNumber));
    }
}
