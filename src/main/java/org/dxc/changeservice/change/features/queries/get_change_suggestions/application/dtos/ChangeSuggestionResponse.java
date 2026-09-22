package org.dxc.changeservice.change.features.queries.get_change_suggestions.application.dtos;

import java.util.UUID;

/**
 * Autocomplete suggestion item representing a matching Change.
 *
 * @param id aggregate identifier
 * @param key human-readable business key
 * @param title change title
 */
public record ChangeSuggestionResponse(UUID id, String key, String title) {
}
