package com.example.chess_backend.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.example.chess_backend.domain.Squares.at;
import static com.example.chess_backend.domain.Squares.play;
import static org.assertj.core.api.Assertions.assertThat;

class ChessBotTest {

    @ParameterizedTest(name = "Stufe {0}")
    @ValueSource(ints = {1, 2, 3})
    void findsMateInOne(int difficulty) {
        Board board = play("f2f3", "e7e5", "g2g4");

        ChessBot.BotMove best = new ChessBot(difficulty).findBestMove(board, Color.BLACK);

        assertThat(best.from()).isEqualTo(at("d8"));
        assertThat(best.to()).isEqualTo(at("h4"));
    }

    @Test
    void capturesUnprotectedQueen() {
        // Die weiße Dame steht ungedeckt auf g5, die schwarze Dame kann sie schlagen.
        Board board = play("e2e4", "e7e5", "d1g4", "a7a6", "g4g5");

        ChessBot.BotMove best = new ChessBot(2).findBestMove(board, Color.BLACK);

        assertThat(best.from()).isEqualTo(at("d8"));
        assertThat(best.to()).isEqualTo(at("g5"));
    }

    @Test
    void searchDoesNotChangeTheBoard() {
        Board board = play("e2e4");

        new ChessBot(1).findBestMove(board, Color.BLACK);

        assertThat(board.getCurrentTurn()).isEqualTo(Color.BLACK);
        assertThat(board.getPiece(at("e4")).getType()).isEqualTo(PieceType.PAWN);
        assertThat(board.getPossibleMoves(at("e7"))).containsExactlyInAnyOrder(at("e6"), at("e5"));
    }

    @Test
    void returnsNullWhenGameIsOver() {
        Board board = play("f2f3", "e7e5", "g2g4", "d8h4");

        assertThat(new ChessBot(1).findBestMove(board, Color.WHITE)).isNull();
    }
}
