package com.tictactoe.web;

import com.tictactoe.game.Game;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API for the game. Each browser session has its own {@link Game}.
 *
 * GET  /api/game            current state
 * POST /api/game/move       {"index": 0-8}
 * POST /api/game/cpu-move   let the computer play (CPU mode)
 * POST /api/game/new-round  clear board, keep scores
 * POST /api/game/reset      clear board and scores
 * PUT  /api/game/mode       {"mode": "PVP" | "CPU"}
 */
@RestController
@RequestMapping("/api/game")
public class GameController {

    static final String SESSION_KEY = "ticTacToeGame";

    public record MoveRequest(@NotNull @Min(0) @Max(8) Integer index) {}

    public record ModeRequest(@NotNull Game.Mode mode) {}

    @GetMapping
    public GameState state(HttpSession session) {
        Game game = game(session);
        synchronized (game) {
            return GameState.from(game);
        }
    }

    @PostMapping("/move")
    public ResponseEntity<GameState> move(@Valid @RequestBody MoveRequest req, HttpSession session) {
        Game game = game(session);
        synchronized (game) {
            boolean ok = !game.isCpuTurn() && game.play(req.index());
            return ResponseEntity.status(ok ? HttpStatus.OK : HttpStatus.CONFLICT).body(GameState.from(game));
        }
    }

    @PostMapping("/cpu-move")
    public GameState cpuMove(HttpSession session) {
        Game game = game(session);
        synchronized (game) {
            game.playCpu();
            return GameState.from(game);
        }
    }

    @PostMapping("/new-round")
    public GameState newRound(HttpSession session) {
        Game game = game(session);
        synchronized (game) {
            game.newRound();
            return GameState.from(game);
        }
    }

    @PostMapping("/reset")
    public GameState reset(HttpSession session) {
        Game game = game(session);
        synchronized (game) {
            game.resetAll();
            return GameState.from(game);
        }
    }

    @PutMapping("/mode")
    public GameState mode(@Valid @RequestBody ModeRequest req, HttpSession session) {
        Game game = game(session);
        synchronized (game) {
            game.setMode(req.mode());
            return GameState.from(game);
        }
    }

    private static Game game(HttpSession session) {
        synchronized (session) {
            Game game = (Game) session.getAttribute(SESSION_KEY);
            if (game == null) {
                game = new Game();
                session.setAttribute(SESSION_KEY, game);
            }
            return game;
        }
    }
}
