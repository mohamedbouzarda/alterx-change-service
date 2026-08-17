package org.dxc.changeservice.change.features.queries.check_change_existence.application;

import java.util.UUID;

/**
 * Query payload for checking whether an active Change exists.
 *
 * @param changeId Change aggregate identifier
 */
public record CheckChangeExistenceQuery(UUID changeId) {
}
