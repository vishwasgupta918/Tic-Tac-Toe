package com.tictactoe.web;

import com.tictactoe.game.Game;
import com.tictactoe.game.Player;
import com.tictactoe.game.Result;

import java.util.ArrayList;
import java.util.List;

/** JSON snapshot of a game sent to the browser. */
public record GameState(
        List<String> board,
        String turn,
        String mode,
        String winner,
        int[] winningLine,
        boolean draw,
        boolean over,
        boolean cpuTurn,
        String status,
        Scores scores) {

    public record Scores(int x, int o, int draw) {}

    public static GameState from(Game game) {
        List<String> board = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) {
            Player p = game.getCell(i);
            board.add(p == null ? null : p.name());
        }
        Result r = game.getResult();
        return new GameState(
                board,
                game.getTurn().name(),
                game.getMode().name(),
                r.winner() == null ? null : r.winner().name(),
                r.line(),
                r.draw(),
                r.isOver(),
                game.isCpuTurn(),
                game.statusText(),
                new Scores(game.getXWins(), game.getOWins(), game.getDraws()));
    }
}
