package org.dxc.changeservice.change.features.queries.get_change_suggestions.application.port.in;

import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.GetChangeSuggestionsQuery;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.dtos.ChangeSuggestionResponse;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;

import java.util.List;

/**
 * Inbound port for the get change suggestions query handler.
 */
public interface IGetChangeSuggestionsHandler
        extends IReturnQueryHandler<List<ChangeSuggestionResponse>, GetChangeSuggestionsQuery> {
}
