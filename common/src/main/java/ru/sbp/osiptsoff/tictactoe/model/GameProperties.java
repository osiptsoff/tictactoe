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
     * game's name, description or other info
     * which can be used to identify private game
     */
    private final PrivateGameProperties privateGameProperties;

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

    /**
     * Can this game be found in general search
     */
    private final boolean isPublic;

    /**
     * @return game's name
     */
    public String getName() {
        return getPrivateGameProperties().getName();
    }
}
