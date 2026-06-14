package org.dxc.changeservice.change.domain.repository;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;

import java.util.Optional;
import java.util.UUID;

/**
 * Command-side repository contract for the Change aggregate.
 * NEVER used by query handlers — query handlers have their own read ports.
 *
 * @author SAADEN Yassin
 */
public interface IChangeRepository {
    /**
     * Persists a change aggregate.
     *
     * @param change aggregate to persist
     * @return persisted aggregate
     */
    Change save(Change change);

    /**
     * Permanently removes a change by identifier.
     *
     * @param changeId change identifier
     */
    void delete(UUID changeId);

    /**
     * Finds a change that is eligible for restoration.
     *
     * @param changeId change identifier
     * @return restorable change if one exists
     */
    Optional<Change> findRestorableById(UUID changeId);

    /**
     * Persists a change after restoration.
     *
     * @param change aggregate to persist as restored
     * @return restored aggregate
     */
    Change saveRestored(Change change);

    /**
     * Finds a change by aggregate identifier.
     *
     * @param id change identifier
     * @return change if found
     */
    Optional<Change> findById(UUID id);

    /**
     * Finds a change by business key.
     *
     * @param key change business key
     * @return change if found
     */
    Optional<Change> findByKey(ChangeKey key);

    /**
     * Checks whether a change key is already assigned.
     *
     * @param key change business key
     * @return {@code true} when the key exists
     */
    boolean existsByKey(ChangeKey key);


}
