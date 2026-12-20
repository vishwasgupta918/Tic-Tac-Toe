package com.tictactoe.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GameControllerTest {

    @Autowired
    MockMvc mvc;

    private void move(MockHttpSession s, int i) throws Exception {
        mvc.perform(post("/api/game/move").session(s)
                .contentType(MediaType.APPLICATION_JSON).content("{\"index\":" + i + "}"))
            .andExpect(status().isOk());
    }

    @Test
    void newSessionStartsWithEmptyBoardAndXToMove() throws Exception {
        mvc.perform(get("/api/game").session(new MockHttpSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.turn").value("X"))
            .andExpect(jsonPath("$.board[0]").doesNotExist())
            .andExpect(jsonPath("$.scores.x").value(0));
    }

    @Test
    void playingAWinningLineUpdatesWinnerAndScore() throws Exception {
        MockHttpSession s = new MockHttpSession();
        for (int i : new int[]{0, 3, 1, 4, 2}) move(s, i);
        mvc.perform(get("/api/game").session(s))
            .andExpect(jsonPath("$.winner").value("X"))
            .andExpect(jsonPath("$.winningLine[2]").value(2))
            .andExpect(jsonPath("$.scores.x").value(1))
            .andExpect(jsonPath("$.status").value("X wins!"));
    }

    @Test
    void takenCellIsRejectedWithConflict() throws Exception {
        MockHttpSession s = new MockHttpSession();
        move(s, 4);
        mvc.perform(post("/api/game/move").session(s)
                .contentType(MediaType.APPLICATION_JSON).content("{\"index\":4}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.turn").value("O"));
    }

    @Test
    void outOfRangeCellIsBadRequest() throws Exception {
        mvc.perform(post("/api/game/move").session(new MockHttpSession())
                .contentType(MediaType.APPLICATION_JSON).content("{\"index\":9}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void cpuModeComputerAnswersAfterHumanMove() throws Exception {
        MockHttpSession s = new MockHttpSession();
        mvc.perform(put("/api/game/mode").session(s)
                .contentType(MediaType.APPLICATION_JSON).content("{\"mode\":\"CPU\"}"))
            .andExpect(jsonPath("$.mode").value("CPU"));
        move(s, 0);
        mvc.perform(post("/api/game/cpu-move").session(s))
            .andExpect(jsonPath("$.board[4]").value("O"))
            .andExpect(jsonPath("$.turn").value("X"));
    }

    @Test
    void sessionsDoNotShareGames() throws Exception {
        MockHttpSession a = new MockHttpSession();
        move(a, 0);
        mvc.perform(get("/api/game").session(new MockHttpSession()))
            .andExpect(jsonPath("$.board[0]").doesNotExist());
    }
}
