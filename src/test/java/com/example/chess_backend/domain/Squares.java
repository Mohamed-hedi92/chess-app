package com.example.chess_backend.domain;

/**
 * Hilfsmethoden, damit die Tests Schachnotation ("e2") statt Zeile und Spalte verwenden.
 */
final class Squares {

    private Squares() {
    }

    /** "a8" ist Zeile 0, Spalte 0; "h1" ist Zeile 7, Spalte 7. */
    static Position at(String square) {
        return new Position('8' - square.charAt(1), square.charAt(0) - 'a');
    }

    static MoveResult move(Board board, String from, String to) {
        return board.move(at(from), at(to));
    }

    /** Spielt Züge wie "e2e4" nacheinander. Bricht ab, wenn einer davon nicht erlaubt ist. */
    static Board play(String... moves) {
        Board board = new Board();
        for (String move : moves) {
            if (!move(board, move.substring(0, 2), move.substring(2)).success()) {
                throw new IllegalArgumentException("Zug nicht erlaubt: " + move);
            }
        }
        return board;
    }
}
