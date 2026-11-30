package ru.sbp.osiptsoff.tictactoe.model;

import lombok.Getter;
import lombok.Setter;

/**
 * State of game.
 */
@Getter
public class GameState {
    /**
     * Game field content
     */
    private final int[][] field;

    /**
     * game-specific id of current turn owner
     */
    @Setter
    private int currentPlayer;

    /**
     * @param fieldDimension field dimension
     */
    public GameState(int fieldDimension) {
        field = new int[fieldDimension][fieldDimension];
    }
}
