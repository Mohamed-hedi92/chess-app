package com.example.chess_backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ChessControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void newGame() throws Exception {
        // Der Server hält nur ein Spiel, deshalb beginnt jeder Test von vorn.
        mockMvc.perform(post("/api/chess/reset")).andExpect(status().isOk());
        settings("{\"difficulty\": 1, \"enabled\": true}");
    }

    @Test
    void acceptsLegalMove() throws Exception {
        moveE2E4()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.gameStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.moveType").value("NORMAL"))
                .andExpect(jsonPath("$.board[4][4].type").value("PAWN"));
    }

    @Test
    void rejectsIllegalMove() throws Exception {
        move(6, 4, 3, 4)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Ungültiger Move"));
    }

    @Test
    void listsPossibleMoves() throws Exception {
        mockMvc.perform(get("/api/chess/moves").param("row", "6").param("col", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void botAnswersOnlyWhenItIsItsTurn() throws Exception {
        mockMvc.perform(post("/api/chess/bot-move"))
                .andExpect(jsonPath("$.success").value(false));

        moveE2E4();

        mockMvc.perform(post("/api/chess/bot-move"))
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void disabledBotDoesNotMove() throws Exception {
        settings("{\"enabled\": false}");
        moveE2E4();

        mockMvc.perform(post("/api/chess/bot-move"))
                .andExpect(jsonPath("$.success").value(false));
    }

    private ResultActions moveE2E4() throws Exception {
        return move(6, 4, 4, 4);
    }

    private ResultActions move(int fromRow, int fromCol, int toRow, int toCol) throws Exception {
        String body = """
                {"fromRow": %d, "fromCol": %d, "toRow": %d, "toCol": %d}
                """.formatted(fromRow, fromCol, toRow, toCol);
        return mockMvc.perform(post("/api/chess/move").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private void settings(String body) throws Exception {
        mockMvc.perform(post("/api/chess/bot/settings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
    }
}
