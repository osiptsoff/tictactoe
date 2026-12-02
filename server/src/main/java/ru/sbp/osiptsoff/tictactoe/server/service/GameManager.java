package ru.sbp.osiptsoff.tictactoe.server.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import lombok.Getter;
import ru.sbp.osiptsoff.tictactoe.model.Id;
import ru.sbp.osiptsoff.tictactoe.server.exception.RegistrationCancelledException;
import ru.sbp.osiptsoff.tictactoe.model.GameProperties;
import ru.sbp.osiptsoff.tictactoe.model.GameState;

/**
 * Controls game lifecycle.
 */
@Getter
public final class GameManager {
    private final Id id;
    private final GameState gameState;
    private final GameProperties gameProperties;
    private final Map<Id, Integer> playerIds = new ConcurrentHashMap<>();

    private volatile int lastPlayerNumber = 0;

    public GameManager(Id id, GameProperties gameProperties) {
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

    // todo add logic

}
