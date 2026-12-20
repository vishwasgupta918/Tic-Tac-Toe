package com.tictactoe.game;

/**
 * Pure, stateless tic tac toe rules.
 * The board is a {@code Player[9]} where index = row * 3 + col and {@code null} = empty.
 */
public final class GameLogic {

    public static final int[][] WIN_LINES = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, // rows
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, // columns
        {0, 4, 8}, {2, 4, 6}             // diagonals
    };

    /** Preferred order when there's nothing to win or block: center, corners, sides. */
    private static final int[] PREFERRED = {4, 0, 2, 6, 8, 1, 3, 5, 7};

    private GameLogic() {}

    public static Player[] emptyBoard() {
        return new Player[9];
    }

    public static Result checkWinner(Player[] board) {
        for (int[] line : WIN_LINES) {
            Player a = board[line[0]];
            if (a != null && a == board[line[1]] && a == board[line[2]]) {
                return new Result(a, line.clone(), false);
            }
        }
        for (Player cell : board) {
            if (cell == null) return new Result(null, null, false);
        }
        return new Result(null, null, true);
    }

    /** Simple CPU: win if possible, else block, else center, corner, side. Returns -1 if board is full. */
    public static int cpuMove(Player[] board, Player me) {
        int win = findWinningMove(board, me);
        if (win >= 0) return win;
        int block = findWinningMove(board, me.next());
        if (block >= 0) return block;
        for (int i : PREFERRED) {
            if (board[i] == null) return i;
        }
        return -1;
    }

    private static int findWinningMove(Player[] board, Player p) {
        for (int i = 0; i < board.length; i++) {
            if (board[i] != null) continue;
            Player[] copy = board.clone();
            copy[i] = p;
            if (checkWinner(copy).winner() == p) return i;
        }
        return -1;
    }
}
