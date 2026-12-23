package com.example.chess_backend.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static com.example.chess_backend.domain.Squares.at;
import static com.example.chess_backend.domain.Squares.move;
import static com.example.chess_backend.domain.Squares.play;
import static org.assertj.core.api.Assertions.assertThat;

class BoardTest {

    @Nested
    @DisplayName("Grundregeln")
    class BasicRules {

        @Test
        void whiteStarts() {
            Board board = new Board();

            assertThat(board.getCurrentTurn()).isEqualTo(Color.WHITE);
            assertThat(move(board, "e7", "e5").success()).isFalse();
        }

        @Test
        void playersAlternate() {
            Board board = play("e2e4");

            assertThat(board.getCurrentTurn()).isEqualTo(Color.BLACK);
            assertThat(move(board, "d2", "d4").success()).isFalse();
        }

        @Test
        void illegalMoveLeavesBoardUnchanged() {
            Board board = new Board();

            assertThat(move(board, "a1", "a5").success()).isFalse();
            assertThat(board.getPiece(at("a1")).getType()).isEqualTo(PieceType.ROOK);
            assertThat(board.getPiece(at("a5"))).isNull();
            assertThat(board.getCurrentTurn()).isEqualTo(Color.WHITE);
        }

        @ParameterizedTest(name = "{0} nach {1}: {2}")
        @CsvSource({
                "e2, e3, true",   // Bauer, ein Feld
                "e2, e4, true",   // Bauer, zwei Felder vom Start
                "e2, e5, false",  // Bauer, drei Felder
                "e2, d3, false",  // Bauer schlägt ins Leere
                "g1, f3, true",   // Springer springt über Figuren
                "g1, g3, false",  // Springer zieht gerade
                "f1, c4, false",  // Läufer ist blockiert
                "d1, d3, false",  // Dame ist blockiert
                "e1, e2, false",  // eigenes Feld ist besetzt
                "e4, e5, false"   // leeres Feld
        })
        void checksMovesFromStartPosition(String from, String to, boolean allowed) {
            assertThat(move(new Board(), from, to).success()).isEqualTo(allowed);
        }

        @Test
        void pawnCapturesDiagonally() {
            Board board = play("e2e4", "d7d5");

            assertThat(move(board, "e4", "d5").success()).isTrue();
            assertThat(board.getPiece(at("d5")).getColor()).isEqualTo(Color.WHITE);
        }
    }

    @Nested
    @DisplayName("Rochade")
    class Castling {

        @Test
        void kingsideMovesKingAndRook() {
            Board board = play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5");

            MoveResult result = move(board, "e1", "g1");

            assertThat(result.moveType()).isEqualTo(MoveType.CASTLING_KINGSIDE);
            assertThat(board.getPiece(at("g1")).getType()).isEqualTo(PieceType.KING);
            assertThat(board.getPiece(at("f1")).getType()).isEqualTo(PieceType.ROOK);
            assertThat(board.getPiece(at("h1"))).isNull();
        }

        @Test
        void queensideMovesKingAndRook() {
            Board board = play("d2d4", "d7d5", "b1c3", "b8c6", "c1f4", "c8f5", "d1d2", "d8d7");

            MoveResult result = move(board, "e1", "c1");

            assertThat(result.moveType()).isEqualTo(MoveType.CASTLING_QUEENSIDE);
            assertThat(board.getPiece(at("c1")).getType()).isEqualTo(PieceType.KING);
            assertThat(board.getPiece(at("d1")).getType()).isEqualTo(PieceType.ROOK);
            assertThat(board.getPiece(at("a1"))).isNull();
        }

        @Test
        void notAllowedAfterKingHasMoved() {
            Board board = play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5",
                    "e1e2", "a7a6", "e2e1", "a6a5");

            assertThat(move(board, "e1", "g1").success()).isFalse();
        }

        @Test
        void notAllowedAfterRookHasMoved() {
            Board board = play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5",
                    "h1g1", "a7a6", "g1h1", "a6a5");

            assertThat(move(board, "e1", "g1").success()).isFalse();
        }

        @Test
        void notAllowedThroughAttackedSquare() {
            // Der Läufer auf a6 bedroht f1.
            Board board = play("e2e4", "b7b6", "g1f3", "c8a6", "g2g3", "h7h6", "f1h3", "h6h5");

            assertThat(move(board, "e1", "g1").success()).isFalse();
        }
    }

    @Nested
    @DisplayName("En passant")
    class EnPassant {

        @Test
        void removesCapturedPawn() {
            Board board = play("e2e4", "a7a6", "e4e5", "d7d5");

            MoveResult result = move(board, "e5", "d6");

            assertThat(result.moveType()).isEqualTo(MoveType.EN_PASSANT);
            assertThat(board.getPiece(at("d6")).getColor()).isEqualTo(Color.WHITE);
            assertThat(board.getPiece(at("d5"))).isNull();
        }

        @Test
        void onlyAllowedDirectlyAfterDoubleStep() {
            Board board = play("e2e4", "a7a6", "e4e5", "d7d5", "h2h3", "a6a5");

            assertThat(move(board, "e5", "d6").success()).isFalse();
        }
    }

    @Nested
    @DisplayName("Bauernumwandlung")
    class Promotion {

        private Board pawnBeforePromotion() {
            return play("a2a4", "b7b5", "a4b5", "a7a6", "b5a6", "h7h6", "a6a7", "h6h5");
        }

        @Test
        void becomesQueenByDefault() {
            Board board = pawnBeforePromotion();

            MoveResult result = move(board, "a7", "b8");

            assertThat(result.moveType()).isEqualTo(MoveType.PROMOTION);
            assertThat(board.getPiece(at("b8")).getType()).isEqualTo(PieceType.QUEEN);
        }

        @ParameterizedTest
        @EnumSource(value = PieceType.class, names = {"QUEEN", "ROOK", "BISHOP", "KNIGHT"})
        void becomesChosenPiece(PieceType chosen) {
            Board board = pawnBeforePromotion();

            board.move(at("a7"), at("b8"), chosen);

            assertThat(board.getPiece(at("b8")).getType()).isEqualTo(chosen);
            assertThat(board.getPiece(at("b8")).getColor()).isEqualTo(Color.WHITE);
        }

        @ParameterizedTest
        @EnumSource(value = PieceType.class, names = {"KING", "PAWN"})
        void rejectsKingAndPawn(PieceType chosen) {
            Board board = pawnBeforePromotion();

            MoveResult result = board.move(at("a7"), at("b8"), chosen);

            assertThat(result.success()).isFalse();
            assertThat(board.getPiece(at("a7")).getType()).isEqualTo(PieceType.PAWN);
            assertThat(board.getCurrentTurn()).isEqualTo(Color.WHITE);
        }
    }

    @Nested
    @DisplayName("Schach, Matt und Patt")
    class GameEnd {

        @Test
        void checkMustBeAnswered() {
            Board board = play("d2d4", "e7e6", "h2h3", "f8b4");

            assertThat(board.getGameStatus()).isEqualTo(GameStatus.CHECK);
            assertThat(move(board, "h3", "h4").success()).isFalse();
            assertThat(move(board, "c2", "c3").success()).isTrue();
        }

        @Test
        void pinnedPieceCannotMove() {
            // Der Springer auf c3 schützt den König vor dem Läufer auf b4.
            Board board = play("d2d4", "e7e6", "b1c3", "f8b4");

            assertThat(board.getPossibleMoves(at("c3"))).isEmpty();
        }

        @Test
        void foolsMateWinsForBlack() {
            Board board = play("f2f3", "e7e5", "g2g4", "d8h4");

            assertThat(board.getGameStatus()).isEqualTo(GameStatus.BLACK_WINS);
            assertThat(move(board, "a2", "a3").success()).isFalse();
        }

        @Test
        void scholarsMateWinsForWhite() {
            Board board = play("e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g8f6", "h5f7");

            assertThat(board.getGameStatus()).isEqualTo(GameStatus.WHITE_WINS);
        }

        @Test
        void stalemateIsADraw() {
            // Kürzeste bekannte Partie, die mit Patt endet (10 Züge).
            Board board = play("e2e3", "a7a5", "d1h5", "a8a6", "h5a5", "h7h5", "h2h4", "a6h6",
                    "a5c7", "f7f6", "c7d7", "e8f7", "d7b7", "d8d3", "b7b8", "d3h7",
                    "b8c8", "f7g6", "c8e6");

            assertThat(board.getGameStatus()).isEqualTo(GameStatus.STALEMATE);
        }
    }

    /**
     * Perft: zählt alle Zugfolgen mit n Halbzügen. Die richtigen Werte sind bekannt,
     * deshalb fällt fast jeder Fehler in den Zugregeln hier auf.
     */
    @ParameterizedTest(name = "Tiefe {0}: {1} Zugfolgen")
    @CsvSource({"1, 20", "2, 400", "3, 8902"})
    void perftFromStartPosition(int depth, long expected) {
        assertThat(perft(new Board(), depth)).isEqualTo(expected);
    }

    private static long perft(Board board, int depth) {
        if (depth == 0) return 1;

        long count = 0;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position from = new Position(row, col);
                Piece piece = board.getPiece(from);
                if (piece == null || piece.getColor() != board.getCurrentTurn()) continue;

                for (Position to : board.getPossibleMoves(from)) {
                    Board next = board.copy();
                    next.move(from, to);
                    count += perft(next, depth - 1);
                }
            }
        }
        return count;
    }
}
