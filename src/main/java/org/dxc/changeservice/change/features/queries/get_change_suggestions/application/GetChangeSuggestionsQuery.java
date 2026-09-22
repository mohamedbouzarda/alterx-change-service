package org.dxc.changeservice.change.features.queries.get_change_suggestions.application;

import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;

/**
 * Query for retrieving Change autocomplete suggestions.
 *
 * @param text trimmed search query
 * @param limit maximum number of suggestions (1..10)
 * @param readScope server-derived read visibility constraints
 */
public record GetChangeSuggestionsQuery(String text, int limit, ChangeReadScope readScope) {
}
