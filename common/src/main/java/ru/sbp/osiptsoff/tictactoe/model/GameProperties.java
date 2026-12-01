package ru.sbp.osiptsoff.tictactoe.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Info describing game.
 */
@Getter
@RequiredArgsConstructor
public class GameProperties {
    /**
     * game's name or description
     */
    private final String name;

    /**
     * game field is N x N, where N is fieldDimension
     */
    private final int fieldDimension;

    /**
     * number of players required to play
     * 2 for now, later will be more
     */
    private final int playersNumber = 2;

    /**
     * time to think on turn
     */
    private final int turnTimeSeconds;
}
