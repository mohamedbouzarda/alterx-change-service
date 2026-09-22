package org.dxc.changeservice.change.features.queries.get_change_suggestions.application.port.out;

import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.projections.ChangeSuggestionProjection;

import java.util.List;

/**
 * Outbound port for retrieving Change autocomplete suggestions matching search text.
 */
public interface IGetChangeSuggestions {

    /**
     * Searches changes matching the given text ordered by ranking relevance and recency.
     *
     * @param text trimmed search query
     * @param limit maximum results to return
     * @param readScope read visibility constraints derived from caller credentials
     * @return list of matching projections
     */
    List<ChangeSuggestionProjection> findSuggestions(String text, int limit, ChangeReadScope readScope);
}
