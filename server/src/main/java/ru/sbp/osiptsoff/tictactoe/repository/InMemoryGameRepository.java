package ru.sbp.osiptsoff.tictactoe.repository;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import lombok.RequiredArgsConstructor;
import ru.sbp.osiptsoff.tictactoe.model.Game;
import ru.sbp.osiptsoff.tictactoe.model.Id;

/**
 * {@link Game} repository keeping games in Concurrent Hash Map.
 */
@RequiredArgsConstructor
public class InMemoryGameRepository implements Repository<Game, Id> {
    private final Map<Id, Game> games = new ConcurrentHashMap<>();

    @Override
    public Game save(Game object) {
        games.put(object.getId(), object);
        return object;
    }

    @Override
    public Collection<Game> getAll() {
        return Collections.unmodifiableCollection(games.values());
    }

    @Override
    public Optional<Game> getById(Id id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public void delete(Id id) {
        games.remove(id);
    }
    
}
