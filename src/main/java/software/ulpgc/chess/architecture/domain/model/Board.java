package software.ulpgc.chess.architecture.domain.model;

import java.util.HashMap;
import java.util.Map;

import static software.ulpgc.chess.architecture.domain.model.Piece.*;

public record Board(Map<Square, Piece> pieces) {

    public Board(Map<Square, Piece> pieces) {
        this.pieces = Map.copyOf(pieces);
    }

    public static Board from(Map<Square, Piece> pieces) {
        return new Board(pieces);
    }

    public static Board initialBoard() {
        return new Board(initialMap());
    }

    private static Map<Square, Piece> initialMap() {
        return Map.ofEntries(
                Map.entry(Square.from("a1"), WhiteRook),
                Map.entry(Square.from("b1"), WhiteKnight),
                Map.entry(Square.from("c1"), WhiteBishop),
                Map.entry(Square.from("d1"), WhiteQueen),
                Map.entry(Square.from("e1"), WhiteKing),
                Map.entry(Square.from("f1"), WhiteBishop),
                Map.entry(Square.from("g1"), WhiteKnight),
                Map.entry(Square.from("h1"), WhiteRook),
                Map.entry(Square.from("a2"), WhitePawn),
                Map.entry(Square.from("b2"), WhitePawn),
                Map.entry(Square.from("c2"), WhitePawn),
                Map.entry(Square.from("d2"), WhitePawn),
                Map.entry(Square.from("e2"), WhitePawn),
                Map.entry(Square.from("f2"), WhitePawn),
                Map.entry(Square.from("g2"), WhitePawn),
                Map.entry(Square.from("h2"), WhitePawn),
                Map.entry(Square.from("a7"), BlackPawn),
                Map.entry(Square.from("b7"), BlackPawn),
                Map.entry(Square.from("c7"), BlackPawn),
                Map.entry(Square.from("d7"), BlackPawn),
                Map.entry(Square.from("e7"), BlackPawn),
                Map.entry(Square.from("f7"), BlackPawn),
                Map.entry(Square.from("g7"), BlackPawn),
                Map.entry(Square.from("h7"), BlackPawn),
                Map.entry(Square.from("a8"), BlackRook),
                Map.entry(Square.from("b8"), BlackKnight),
                Map.entry(Square.from("c8"), BlackBishop),
                Map.entry(Square.from("d8"), BlackQueen),
                Map.entry(Square.from("e8"), BlackKing),
                Map.entry(Square.from("f8"), BlackBishop),
                Map.entry(Square.from("g8"), BlackKnight),
                Map.entry(Square.from("h8"), BlackRook)
        );
    }

    public Piece pieceAt(File file, Rank rank) {
        return pieceAt(new Square(file, rank));
    }

    public Piece pieceAt(String square) {
        return pieceAt(Square.from(square));
    }

    public Piece pieceAt(Square square) {
        return pieces.get(square);
    }

    public Board move(Square from, Square to) {
        Map<Square, Piece> updatedPieces = new HashMap<>(pieces);
        Piece piece = updatedPieces.remove(from);
        updatedPieces.put(to, piece);
        return new Board(updatedPieces);
    }

    public Board move(String from, String to) {
        return move(Square.from(from), Square.from(to));
    }
}
