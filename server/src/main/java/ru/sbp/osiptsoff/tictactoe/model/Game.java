package ru.sbp.osiptsoff.tictactoe.model;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import lombok.Getter;
import ru.sbp.osiptsoff.tictactoe.server.exception.RegistrationCancelledException;

/**
 * Controls game lifecycle.
 */
@Getter
public final class Game {
    private final Id id;
    private final GameState gameState;
    private final GameProperties gameProperties;
    // move to service
    private final Map<Id, Integer> playerIds = new ConcurrentHashMap<>();

    private volatile int lastPlayerNumber = 0;

    public Game(Id id, GameProperties gameProperties) {
        this.id = id;
        this.gameProperties = gameProperties;
        this.gameState = new GameState(gameProperties.getFieldDimension());
    }

    /**
     * add player to game
     * 
     * @param playerId id of player
     */
    public synchronized void addPlayer(Id playerId) {
        if (playerIds.size() >= gameProperties.getPlayersNumber()) {
            throw new RegistrationCancelledException("no more places");
        }

        playerIds.put(playerId, lastPlayerNumber++);
    }

    /**
     * remove player from game
     * 
     * @param playerId id of player
     */
    public synchronized void removePlayer(Id playerId) {
        playerIds.remove(playerId);
    }

}
