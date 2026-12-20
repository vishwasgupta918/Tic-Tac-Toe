package com.tictactoe.game;

/**
 * Outcome of checking a board.
 *
 * @param winner the winning player, or {@code null}
 * @param line   the three winning cell indexes, or {@code null}
 * @param draw   true when the board is full and nobody won
 */
public record Result(Player winner, int[] line, boolean draw) {

    public boolean isOver() {
        return winner != null || draw;
    }

    public boolean isWinningCell(int index) {
        if (line == null) return false;
        for (int i : line) if (i == index) return true;
        return false;
    }
}
