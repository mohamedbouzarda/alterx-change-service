package org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Generic utility for synchronizing a JPA tracked collection with a domain collection.
 * <p>
 * ─────────────────────────────────────────────────────────────────────────────
 * TIME COMPLEXITY: O(n + m) — theoretical minimum.
 *   n = domain collection size
 *   m = existing JPA collection size
 *   k = new items to add (k ≤ n)
 * <p>
 * WHY THIS IS THE FLOOR:
 *   You must read every domain item at least once  → O(n)
 *   You must read every JPA item at least once     → O(m)
 *   Therefore O(n + m) is provably optimal.
 * <p>
 * PASSES:
 *   Pass 1 — O(m)    : Build HashMap from JPA collection  (1 pass over JPA)
 *   Pass 2 — O(n)    : Walk domain collection             (1 pass over domain)
 *                       Each op: map.remove() is O(1)
 *   Pass 3 — O(m)    : removeIf orphans from JPA          (1 pass over JPA)
 *   Pass 4 — O(k)    : addAll new entities                (1 pass, k ≤ n)
 * <p>
 * TOTAL: O(n + 2m) ≡ O(n + m)
 * <p>
 * THE TRICK — jpaLookup.remove(id) serves DUAL purpose:
 *   1. Returns the existing JPA entity if found (for update)
 *   2. Removes it from the map, marking it as "seen"
 *   Entities still in jpaLookup after Pass 2 = never seen = deleted from domain
 *   → These are the orphans to delete. No seenIds set needed.
 * ─────────────────────────────────────────────────────────────────────────────
 */
public final class CollectionSynchronizer {

    private CollectionSynchronizer() {}

    /**
     * Synchronizes a managed JPA collection with the current domain collection.
     *
     * @param <D> domain item type
     * @param <J> JPA entity type
     * @param jpaCollection managed JPA collection to update in place
     * @param domainCollection domain collection containing the desired state
     * @param jpaIdExtractor extracts the stable identifier from a JPA entity
     * @param domainIdExtractor extracts the stable identifier from a domain item
     * @param updater copies mutable domain state into an existing JPA entity
     * @param creator creates a new JPA entity for a new domain item
     */
    public static <D, J> void synchronize(
            Collection<J> jpaCollection,
            List<D> domainCollection,
            Function<J, UUID> jpaIdExtractor,
            Function<D, UUID> domainIdExtractor,
            BiConsumer<D, J> updater,
            Function<D, J> creator) {

        // ── Pass 1: Build lookup map ─────────────────────────────────── O(m)
        // Initial capacity formula prevents HashMap rehashing.
        // (size / 0.75) + 1 ensures load factor never exceeded.
        final Map<UUID, J> jpaLookup = new HashMap<>(initialCapacity(jpaCollection.size()));
        for (J jpaItem : jpaCollection) {
            jpaLookup.put(jpaIdExtractor.apply(jpaItem), jpaItem);
        }

        // ── Pass 2: Walk domain ──────────────────────────────────────── O(n)
        // jpaLookup.remove(id) is O(1):
        //   → non-null result: entity exists → update in-place
        //   → null result:     entity is new → create and stage
        //   → side effect:     removes id from map = marks as "seen"
        // After this loop, jpaLookup contains ONLY orphaned (deleted) entities.
        final List<J> toAdd = new ArrayList<>();
        for (D domainItem : domainCollection) {
            final UUID id = domainIdExtractor.apply(domainItem);
            final J existingJpa = jpaLookup.remove(id); // O(1) — the key trick

            if (existingJpa != null) {
                updater.accept(domainItem, existingJpa); // update tracked entity in-place
            } else {
                toAdd.add(creator.apply(domainItem)); // stage for insertion
            }
        }

        // ── Pass 3: Remove orphans ───────────────────────────────────── O(m)
        // jpaLookup now contains ONLY entities that were NOT in domainCollection.
        // These were deleted from the domain → must be removed from the JPA collection.
        // Hibernate's orphanRemoval = true will issue DELETE SQL on flush.
        if (!jpaLookup.isEmpty()) {
            // containsKey is O(1) — overall removeIf is O(m)
            jpaCollection.removeIf(jpaItem ->
                    jpaLookup.containsKey(jpaIdExtractor.apply(jpaItem)));
        }

        // ── Pass 4: Add new entities ─────────────────────────────────── O(k)
        // k ≤ n. Hibernate will issue INSERT SQL on flush.
        if (!toAdd.isEmpty()) {
            jpaCollection.addAll(toAdd);
        }
    }

    /**
     * Computes the optimal initial capacity for HashMap to prevent rehashing.
     * Formula: ceiling(size / defaultLoadFactor) where loadFactor = 0.75.
     * Example: 10 items → capacity 14, never triggers rehash at 10 entries.
     */
    private static int initialCapacity(int size) {
        if (size == 0) return 16; // HashMap default
        return (int) Math.ceil(size / 0.75);
    }
}
