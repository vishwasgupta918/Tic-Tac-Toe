package com.tictactoe.game;

/** The two marks on the board. */
public enum Player {
    X, O;

    public Player next() {
        return this == X ? O : X;
    }
}
