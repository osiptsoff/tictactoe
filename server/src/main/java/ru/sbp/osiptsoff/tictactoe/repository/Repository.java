package ru.sbp.osiptsoff.tictactoe.repository;

import java.util.Collection;
import java.util.Optional;

import ru.sbp.osiptsoff.tictactoe.model.Id;

/**
 * Objects repository, thread safety expected
 */
public interface Repository<T, U extends Id> {
    /**
     * Save object to repository.
     * 
     * @param object object
     * 
     * @return saved object
     */
    T save(T object);

    /**
     * Get all objects from repository.
     * 
     * @return all objects
     */
    Collection<T> getAll();

    /**
     * Get one object from repository by id.
     * 
     * @param id id
     * 
     * @return optional object
     */
    Optional<T> getById(U id);

    /**
     * Remove object from repository.
     * 
     * @param id id
     */
    void delete(U id);

}
