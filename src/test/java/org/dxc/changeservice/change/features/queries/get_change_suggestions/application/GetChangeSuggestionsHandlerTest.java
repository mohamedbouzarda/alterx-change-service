package org.dxc.changeservice.change.features.queries.get_change_suggestions.application;

import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.dtos.ChangeSuggestionResponse;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.port.out.IGetChangeSuggestions;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.projections.ChangeSuggestionProjection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("GetChangeSuggestionsHandler application query handler")
@ExtendWith(MockitoExtension.class)
class GetChangeSuggestionsHandlerTest {

    @Mock
    private IGetChangeSuggestions getChangeSuggestions;

    @InjectMocks
    private GetChangeSuggestionsHandler handler;

    @Test
    void given_valid_query_when_handled_then_projections_are_mapped_to_response_dtos() {
        UUID id = UUID.randomUUID();
        ChangeReadScope readScope = ChangeReadScope.fullAccess();
        GetChangeSuggestionsQuery query = new GetChangeSuggestionsQuery("network", 5, readScope);

        when(getChangeSuggestions.findSuggestions("network", 5, readScope)).thenReturn(List.of(
                new ChangeSuggestionProjection(id, "CHG-202609-0018", "Network maintenance")
        ));

        List<ChangeSuggestionResponse> result = handler.handle(query);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(id);
        assertThat(result.getFirst().key()).isEqualTo("CHG-202609-0018");
        assertThat(result.getFirst().title()).isEqualTo("Network maintenance");
        verify(getChangeSuggestions).findSuggestions("network", 5, readScope);
    }

    @Test
    void given_query_with_no_matches_when_handled_then_returns_empty_list() {
        ChangeReadScope readScope = ChangeReadScope.fullAccess();
        GetChangeSuggestionsQuery query = new GetChangeSuggestionsQuery("nonexistent", 5, readScope);

        when(getChangeSuggestions.findSuggestions("nonexistent", 5, readScope)).thenReturn(List.of());

        List<ChangeSuggestionResponse> result = handler.handle(query);

        assertThat(result).isEmpty();
        verify(getChangeSuggestions).findSuggestions("nonexistent", 5, readScope);
    }
}
