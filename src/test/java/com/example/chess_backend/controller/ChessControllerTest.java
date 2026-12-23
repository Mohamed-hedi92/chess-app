package com.example.chess_backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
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

    /** Steht für einen Besucher. JUnit legt pro Test eine neue Session an, also auch ein neues Spiel. */
    private final MockHttpSession visitor = new MockHttpSession();

    @BeforeEach
    void easyBot() throws Exception {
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
        mockMvc.perform(get("/api/chess/moves").session(visitor).param("row", "6").param("col", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void botAnswersOnlyWhenItIsItsTurn() throws Exception {
        mockMvc.perform(post("/api/chess/bot-move").session(visitor))
                .andExpect(jsonPath("$.success").value(false));

        moveE2E4();

        mockMvc.perform(post("/api/chess/bot-move").session(visitor))
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void disabledBotDoesNotMove() throws Exception {
        settings("{\"enabled\": false}");
        moveE2E4();

        mockMvc.perform(post("/api/chess/bot-move").session(visitor))
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void everyVisitorHasTheirOwnBoard() throws Exception {
        moveE2E4();

        mockMvc.perform(get("/api/chess/board").session(new MockHttpSession()))
                .andExpect(jsonPath("$.boardArray[6][4].type").value("PAWN"))
                .andExpect(jsonPath("$.currentTurn").value("WHITE"));
        mockMvc.perform(get("/api/chess/board").session(visitor))
                .andExpect(jsonPath("$.boardArray[4][4].type").value("PAWN"))
                .andExpect(jsonPath("$.currentTurn").value("BLACK"));
    }

    @Test
    void resetStartsANewGame() throws Exception {
        moveE2E4();

        mockMvc.perform(post("/api/chess/reset").session(visitor)).andExpect(status().isOk());

        mockMvc.perform(get("/api/chess/board").session(visitor))
                .andExpect(jsonPath("$.boardArray[6][4].type").value("PAWN"))
                .andExpect(jsonPath("$.currentTurn").value("WHITE"));
    }

    private ResultActions moveE2E4() throws Exception {
        return move(6, 4, 4, 4);
    }

    private ResultActions move(int fromRow, int fromCol, int toRow, int toCol) throws Exception {
        String body = """
                {"fromRow": %d, "fromCol": %d, "toRow": %d, "toCol": %d}
                """.formatted(fromRow, fromCol, toRow, toCol);
        return mockMvc.perform(post("/api/chess/move").session(visitor).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private void settings(String body) throws Exception {
        mockMvc.perform(post("/api/chess/bot/settings").session(visitor).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
    }
}
