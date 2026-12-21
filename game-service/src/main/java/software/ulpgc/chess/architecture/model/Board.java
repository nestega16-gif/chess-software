package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public record Board(Map<Square, Piece> pieces) {
    static Board initialBoard() {
        return new Board(initialMap());
    }

    private static Map<Square, Piece> initialMap() {
        return new HashMap<>(Map.ofEntries(
                Map.entry(Square.from("a1"), Piece.from("R")),
                Map.entry(Square.from("b1"), Piece.from("N")),
                Map.entry(Square.from("c1"), Piece.from("B")),
                Map.entry(Square.from("d1"), Piece.from("Q")),
                Map.entry(Square.from("e1"), Piece.from("K")),
                Map.entry(Square.from("f1"), Piece.from("B")),
                Map.entry(Square.from("g1"), Piece.from("N")),
                Map.entry(Square.from("h1"), Piece.from("R")),
                Map.entry(Square.from("a2"), Piece.from("P")),
                Map.entry(Square.from("b2"), Piece.from("P")),
                Map.entry(Square.from("c2"), Piece.from("P")),
                Map.entry(Square.from("d2"), Piece.from("P")),
                Map.entry(Square.from("e2"), Piece.from("P")),
                Map.entry(Square.from("f2"), Piece.from("P")),
                Map.entry(Square.from("g2"), Piece.from("P")),
                Map.entry(Square.from("h2"), Piece.from("P")),
                Map.entry(Square.from("a7"), Piece.from("p")),
                Map.entry(Square.from("b7"), Piece.from("p")),
                Map.entry(Square.from("c7"), Piece.from("p")),
                Map.entry(Square.from("d7"), Piece.from("p")),
                Map.entry(Square.from("e7"), Piece.from("p")),
                Map.entry(Square.from("f7"), Piece.from("p")),
                Map.entry(Square.from("g7"), Piece.from("p")),
                Map.entry(Square.from("h7"), Piece.from("p")),
                Map.entry(Square.from("a8"), Piece.from("r")),
                Map.entry(Square.from("b8"), Piece.from("n")),
                Map.entry(Square.from("c8"), Piece.from("b")),
                Map.entry(Square.from("d8"), Piece.from("q")),
                Map.entry(Square.from("e8"), Piece.from("k")),
                Map.entry(Square.from("f8"), Piece.from("b")),
                Map.entry(Square.from("g8"), Piece.from("n")),
                Map.entry(Square.from("h8"), Piece.from("r"))
        ));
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
        Map<Square,Piece> newPieces = new HashMap<>(pieces);
        newPieces.put(to, newPieces.remove(from));
        return new Board(newPieces);
    }

    public Board move(String from, String to) {
        return move(Square.from(from), Square.from(to));
    }

    public Board move(Move move) { return move(move.from(), move.to()); }

    public Board with(Square square, Piece piece) {
        Map<Square,Piece> newPieces = new HashMap<>(pieces);
        newPieces.put(square, piece);
        return new Board(newPieces);
    }

    public Board without(Square square) {
        Map<Square,Piece> newPieces = new HashMap<>(pieces);
        newPieces.remove(square);
        return new Board(Map.copyOf(newPieces));
    }

    public boolean isPathClear(Move move) { return isPathClear(move.from(), move.to()); }

    public boolean isPathClear(Square from, Square to) {
        if (towards(from, to).equals(to)) return true;
        return !pieces.containsKey(towards(from, to)) && isPathClear(towards(from, to), to);
    }

    private Square towards(Square from, Square to) {
        return Square.of(nextRank(from.rank(),to.rank()), nextFile(from.file(),to.file()));
    }

    private int nextFile(File from, File to) {
        return from.getValue() + Integer.signum(to.getValue() - from.getValue()) -1;
    }

    private int nextRank(Rank from, Rank to) {
        return from.getValue() + Integer.signum(to.getValue() - from.getValue()) -1;
    }

    public Square kingSquare(Color color) {
        return pieces.entrySet().stream()
                                .filter(e -> e.getValue().isKing() && e.getValue().color() == color)
                                .map(Map.Entry::getKey)
                                .findFirst()
                                .orElseThrow();
    }

    public Stream<Square> whitePieceSquares(){ return squareOfPiecesBy(Color.White); }

    public Stream<Square> blackPieceSquares(){  return squareOfPiecesBy(Color.Black); }

    private Stream<Square> squareOfPiecesBy(Color color){
        return pieces().entrySet().stream()
                .filter(entry -> entry.getValue().color() == color)
                .map(Map.Entry::getKey);
    }
}
