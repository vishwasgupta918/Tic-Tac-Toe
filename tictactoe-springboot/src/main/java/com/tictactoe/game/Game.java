package com.tictactoe.game;

/**
 * Game state: board, whose turn it is, mode and scores.
 * Contains no UI code, so it can be unit-tested or reused by a console / web front end.
 */
public class Game {

    public enum Mode { PVP, CPU }

    private Player[] board = GameLogic.emptyBoard();
    private Player turn = Player.X;
    private Player starter = Player.X;
    private Mode mode = Mode.PVP;
    private Result result = GameLogic.checkWinner(board);
    private int xWins, oWins, draws;

    /** Places the current player's mark. Returns false if the move is not allowed. */
    public boolean play(int index) {
        if (index < 0 || index > 8 || board[index] != null || result.isOver()) return false;
        board[index] = turn;
        turn = turn.next();
        result = GameLogic.checkWinner(board);
        if (result.winner() == Player.X) xWins++;
        else if (result.winner() == Player.O) oWins++;
        else if (result.draw()) draws++;
        return true;
    }

    /** In CPU mode the computer always plays O. */
    public boolean isCpuTurn() {
        return mode == Mode.CPU && turn == Player.O && !result.isOver();
    }

    public void playCpu() {
        if (isCpuTurn()) play(GameLogic.cpuMove(board, Player.O));
    }

    /** Clears the board and alternates who starts. Scores are kept. */
    public void newRound() {
        starter = starter.next();
        turn = starter;
        clearBoard();
    }

    /** Clears the board and all scores; X starts. */
    public void resetAll() {
        xWins = oWins = draws = 0;
        starter = Player.X;
        turn = Player.X;
        clearBoard();
    }

    public void setMode(Mode newMode) {
        if (newMode == mode) return;
        mode = newMode;
        resetAll();
    }

    private void clearBoard() {
        board = GameLogic.emptyBoard();
        result = GameLogic.checkWinner(board);
    }

    public String statusText() {
        if (result.winner() != null) return result.winner() + " wins!";
        if (result.draw()) return "It's a draw";
        if (isCpuTurn()) return "Computer is thinking...";
        return turn + "'s turn";
    }

    public Player getCell(int index) { return board[index]; }
    public Player getTurn() { return turn; }
    public Mode getMode() { return mode; }
    public Result getResult() { return result; }
    public int getXWins() { return xWins; }
    public int getOWins() { return oWins; }
    public int getDraws() { return draws; }
}
