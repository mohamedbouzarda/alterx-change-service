package org.dxc.changeservice.change.features.queries.get_change_suggestions.application.projections;

import java.util.UUID;

/**
 * Read projection for Change autocomplete suggestions.
 *
 * @param id aggregate identifier
 * @param changeKey human-readable business key
 * @param title change title
 */
public record ChangeSuggestionProjection(UUID id, String changeKey, String title) {
}
