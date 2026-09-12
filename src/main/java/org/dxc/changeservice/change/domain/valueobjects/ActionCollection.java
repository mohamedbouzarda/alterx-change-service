package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.shared.domain.exceptions.DuplicateEntityException;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;

import java.util.*;

/**
 * First-class collection: ActionCollection.
 * <p>
 * Enforces: no duplicate Action IDs within the same Change.
 * <p>
 * Internal storage: {@code LinkedHashMap<UUID, Action>}.
 * <ul>
 *   <li>add()              — O(1) containsKey + O(1) put</li>
 *   <li>remove()           — O(1) remove by key</li>
 *   <li>findById()         — O(1) get</li>
 *   <li>toUnmodifiableList — O(n), unavoidable for a List view</li>
 * </ul>
 * LinkedHashMap preserves insertion order, giving {@code toUnmodifiableList()}
 * the same deterministic ordering as a plain ArrayList.
 * <p>
 * Design note: bulk state-mutation operations (cancel and releaseForExecution)
 * are intentionally NOT on this collection. Those methods
 * are package-private on {@link Action}, and only {@link Change}
 * — which shares the {@code entities} package — may call them directly via iteration.
 * This keeps the package boundary clean and prevents accidental mutation from
 * outside the aggregate.
 *
 */
public final class ActionCollection {

    private final Map<UUID, Action> store;

    private ActionCollection(Map<UUID, Action> store) {
        this.store = store;
    }

    /**
     * Creates an empty action collection.
     *
     * @return empty collection
     */
    public static ActionCollection empty() {
        return new ActionCollection(new LinkedHashMap<>());
    }

    /**
     * Creates an action collection from the provided actions.
     *
     * @param actions actions to include
     * @return collection containing the actions in insertion order
     */
    public static ActionCollection of(Action... actions) {
        return new ActionCollection(validatedActions(actions, Set.of()));
    }

    /**
     * Adds Actions atomically after validating the full batch.
     *
     * @param actions actions to add
     */
    public void add(Action... actions) {
        store.putAll(validatedActions(actions, store.keySet()));
    }

    /**
     * O(1) removal by key.
     *
     * @param actions actions to remove
     */
    public void remove(Action... actions) {
        if (actions == null)
            throw new InvalidValueObjectException("Action must not be null.");
        Arrays.stream(actions).forEach(action -> {
            if (action == null)
                throw new InvalidValueObjectException("Action must not be null.");
            store.remove(action.getId());
        });
    }

    /**
     * Returns true only when the collection is non-empty and every Action is READY_FOR_EXECUTION.
     *
     * @return {@code true} when all actions are ready for execution
     */
    public boolean areReadyForExecution() {
        return !store.isEmpty() && store.values().stream()
                .allMatch(action -> action.getStatus() == ActionStatus.READY_FOR_EXECUTION);
    }

    /**
     * Returns true only when the collection is non-empty and every Action is DONE.
     *
     * @return {@code true} when all actions are done
     */
    public boolean areDone() {
        return checkAllMatchStatus(ActionStatus.DONE);
    }

    /**
     * O(1) lookup by key.
     *
     * @param id action identifier
     * @return action if it exists in this collection
     */
    public Optional<Action> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    /**
     * O(n) — unavoidable for a List view.
     * Insertion order is preserved by LinkedHashMap.
     *
     * @return immutable actions in insertion order
     */
    public List<Action> toUnmodifiableList() {
        return List.copyOf(store.values());
    }

    /**
     * Returns the number of actions in the collection.
     *
     * @return action count
     */
    public int size() {
        return store.size();
    }

    /**
     * Indicates whether the collection contains no actions.
     *
     * @return {@code true} when empty
     */
    public boolean isEmpty() {
        return store.isEmpty();
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private boolean checkAllMatchStatus(ActionStatus expected) {
        return !store.isEmpty() && store.values().stream()
                .allMatch(action -> action.getStatus() == expected);
    }

    private static Map<UUID, Action> validatedActions(Action[] actions,
                                                       Set<UUID> unavailableIds) {
        if (actions == null)
            throw new InvalidValueObjectException("Action list must not be null.");
        Map<UUID, Action> validated = new LinkedHashMap<>(Math.max(16, actions.length * 2));
        Arrays.stream(actions).forEach(action ->
                addValidatedAction(action, unavailableIds, validated));
        return validated;
    }

    private static void addValidatedAction(Action action,
                                           Set<UUID> unavailableIds,
                                           Map<UUID, Action> validated) {
        if (action == null)
            throw new InvalidValueObjectException("Action must not be null.");
        if (unavailableIds.contains(action.getId())
                || validated.put(action.getId(), action) != null)
            throw new DuplicateEntityException("Action", action.getId());
    }
}
