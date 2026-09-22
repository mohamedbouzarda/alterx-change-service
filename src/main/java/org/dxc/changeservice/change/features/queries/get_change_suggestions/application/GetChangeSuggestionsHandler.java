package org.dxc.changeservice.change.features.queries.get_change_suggestions.application;

import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.dtos.ChangeSuggestionResponse;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.port.in.IGetChangeSuggestionsHandler;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.port.out.IGetChangeSuggestions;

import java.util.List;

/**
 * Application query handler resolving Change autocomplete suggestions.
 */
public class GetChangeSuggestionsHandler implements IGetChangeSuggestionsHandler {

    private final IGetChangeSuggestions getChangeSuggestions;

    public GetChangeSuggestionsHandler(IGetChangeSuggestions getChangeSuggestions) {
        this.getChangeSuggestions = getChangeSuggestions;
    }

    @Override
    public List<ChangeSuggestionResponse> handle(GetChangeSuggestionsQuery query) {
        return getChangeSuggestions.findSuggestions(query.text(), query.limit(), query.readScope())
                .stream()
                .map(projection -> new ChangeSuggestionResponse(
                        projection.id(),
                        projection.changeKey(),
                        projection.title()))
                .toList();
    }
}
