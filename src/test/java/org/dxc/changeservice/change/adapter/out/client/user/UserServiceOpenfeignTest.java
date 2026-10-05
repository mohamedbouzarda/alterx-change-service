package org.dxc.changeservice.change.adapter.out.client.user;

import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("UserServiceOpenfeign client adapter")
class UserServiceOpenfeignTest {

    @Test
    void given_user_id_when_access_context_is_found_then_client_response_is_returned() {
        UserServiceOpenfeignClient client = mock(UserServiceOpenfeignClient.class);
        UserServiceOpenfeign adapter = new UserServiceOpenfeign(client);
        UserAccessContext response = new UserAccessContext("user-1", true, Set.of("TEAM_LEAD"), "campus-1", "user-1");
        when(client.findAccessContextByUserId("user-1")).thenReturn(Optional.of(response));

        Optional<UserAccessContext> found = adapter.findAccessContextByUserId("user-1");

        assertThat(found).contains(response);
        verify(client).findAccessContextByUserId("user-1");
    }

    @Test
    void given_access_context_lookup_failure_when_fallback_runs_then_empty_optional_is_returned() {
        UserServiceOpenfeign adapter = new UserServiceOpenfeign(mock(UserServiceOpenfeignClient.class));

        Optional<UserAccessContext> found = adapter.fallbackFindAccessContext("user-1", new RuntimeException("down"));

        assertThat(found).isEmpty();
    }

}
