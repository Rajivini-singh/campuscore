package com.studentmanagement.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository interface defining contract for basic persistence operations.
 *
 * @param <T>  Entity type
 * @param <ID> Unique identifier type
 */
public interface Repository<T, ID> {

    /**
     * Retrieves an entity by its identifier.
     *
     * @param id identifier
     * @return Optional containing entity if found, empty otherwise
     */
    Optional<T> findById(ID id);

    /**
     * Retrieves all entities.
     *
     * @return unmodifiable list of entities
     */
    List<T> findAll();

    /**
     * Saves an entity (inserts if new, updates if exists).
     * Immediately persists changes to storage.
     *
     * @param entity the entity to save
     * @return the saved entity
     */
    T save(T entity);

    /**
     * Saves all given entities to storage.
     *
     * @param entities collection of entities
     * @return list of saved entities
     */
    List<T> saveAll(List<T> entities);

    /**
     * Deletes an entity by its identifier.
     *
     * @param id identifier
     * @return true if deleted, false if not found
     */
    boolean deleteById(ID id);

    /**
     * Verifies if an entity with the given identifier exists.
     *
     * @param id identifier
     * @return true if exists, false otherwise
     */
    boolean existsById(ID id);

    /**
     * Returns the total count of entities.
     *
     * @return count
     */
    long count();

    /**
     * Reloads data from persistent storage into memory.
     */
    void reload();

    /**
     * Clears all entities from memory and removes/empties persistent storage.
     */
    void clear();
}
