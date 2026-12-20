package com.tictactoe.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameLogicTest {

    /** "XXXOO...." -> board, '.' = empty. */
    private static Player[] b(String s) {
        Player[] board = new Player[9];
        for (int i = 0; i < 9; i++) {
            char c = s.charAt(i);
            board[i] = c == 'X' ? Player.X : c == 'O' ? Player.O : null;
        }
        return board;
    }

    @Test
    void detectsRowWin() {
        assertEquals(Player.X, GameLogic.checkWinner(b("XXXOO....")).winner());
    }

    @Test
    void detectsDiagonalWinWithLine() {
        assertArrayEquals(new int[]{0, 4, 8}, GameLogic.checkWinner(b("O.XXO.X.O")).line());
    }

    @Test
    void reportsDrawOnFullBoardWithoutWinner() {
        Result r = GameLogic.checkWinner(b("XOXXOOOXX"));
        assertNull(r.winner());
        assertTrue(r.draw());
    }

    @Test
    void cpuTakesWinningMove() {
        assertEquals(5, GameLogic.cpuMove(b("XX.OO...X"), Player.O));
    }

    @Test
    void cpuBlocksOpponentsWinningMove() {
        assertEquals(2, GameLogic.cpuMove(b("XX..O...."), Player.O));
    }

    @Test
    void cpuPrefersCenterOnEmptyBoard() {
        assertEquals(4, GameLogic.cpuMove(GameLogic.emptyBoard(), Player.O));
    }
}
