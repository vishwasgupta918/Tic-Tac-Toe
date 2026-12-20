package com.tictactoe.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void xWinIsCountedOnce() {
        Game g = new Game();
        for (int i : new int[]{0, 3, 1, 4, 2}) g.play(i);
        assertEquals(Player.X, g.getResult().winner());
        assertEquals(1, g.getXWins());
        assertFalse(g.play(8), "no moves after the game is over");
        assertEquals(1, g.getXWins());
    }

    @Test
    void cannotPlayOnTakenCell() {
        Game g = new Game();
        assertTrue(g.play(0));
        assertFalse(g.play(0));
        assertEquals(Player.O, g.getTurn());
    }

    @Test
    void newRoundAlternatesStarterAndKeepsScore() {
        Game g = new Game();
        for (int i : new int[]{0, 3, 1, 4, 2}) g.play(i);
        g.newRound();
        assertEquals(Player.O, g.getTurn());
        assertNull(g.getCell(0));
        assertEquals(1, g.getXWins());
    }

    @Test
    void switchingModeResetsScores() {
        Game g = new Game();
        for (int i : new int[]{0, 3, 1, 4, 2}) g.play(i);
        g.setMode(Game.Mode.CPU);
        assertEquals(0, g.getXWins());
        assertEquals(Player.X, g.getTurn());
    }

    @Test
    void cpuPlaysOAfterHumanMove() {
        Game g = new Game();
        g.setMode(Game.Mode.CPU);
        g.play(0);
        assertTrue(g.isCpuTurn());
        g.playCpu();
        assertEquals(Player.O, g.getCell(4));
        assertEquals(Player.X, g.getTurn());
    }
}
