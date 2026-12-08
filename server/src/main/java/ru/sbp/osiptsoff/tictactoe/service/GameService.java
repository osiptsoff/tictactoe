package ru.sbp.osiptsoff.tictactoe.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.sbp.osiptsoff.tictactoe.model.Game;
import ru.sbp.osiptsoff.tictactoe.model.GameProperties;
import ru.sbp.osiptsoff.tictactoe.model.Id;
import ru.sbp.osiptsoff.tictactoe.model.PrivateGameProperties;
import ru.sbp.osiptsoff.tictactoe.repository.Repository;
import ru.sbp.osiptsoff.tictactoe.server.handler.auth.id.IdGenerator;

/**
 * Games business logic
 */
@RequiredArgsConstructor
public class GameService {
    private static final Logger LOG = LoggerFactory.getLogger(GameService.class);

    @Getter(AccessLevel.PRIVATE)
    private final IdGenerator idGenerator;

    @Getter(AccessLevel.PRIVATE)
    private final Repository<Game, Id> gameRepository;

    /**
     * @return collection of public games
     */
    public Collection<Game> getPublicGames() {
        return getGameRepository().getAll().stream()
            .filter(g -> g.getGameProperties().isPublic())
            .toList();
    }

    /**
     * @param privateGameProperties properties of provate game
     * 
     * @return private game
     */
    public Optional<Game> getPrivateGame(PrivateGameProperties privateGameProperties) {
        List<Game> qualifiedPrivateGames = getGameRepository().getAll().stream()
            .filter(g -> g.getGameProperties().getPrivateGameProperties().equals(privateGameProperties))
            .toList();

        if (qualifiedPrivateGames.size() > 1) {
            LOG.warn("more then one private game qualifies parameters, first one chosen");
        }

        return qualifiedPrivateGames.isEmpty()
            ? Optional.empty()
            : Optional.of(qualifiedPrivateGames.get(0));
    }

    /**
     * @param id id of game
     * 
     * @return game
     */
    public Optional<Game> getGameById(Id id) {
        return getGameRepository().getById(id);
    }

    /**
     * Create new game with given properties
     * 
     * @param gameProperties game properties
     * 
     * @return newly created game
     */
    public Game createGame(GameProperties gameProperties) {
        Game game = new Game(getIdGenerator().newId(), gameProperties);

        return getGameRepository().save(game);
    }
}
