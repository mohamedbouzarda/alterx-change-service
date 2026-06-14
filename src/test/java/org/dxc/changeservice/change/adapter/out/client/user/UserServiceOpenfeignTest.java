package org.dxc.changeservice.change.adapter.out.client.user;

import org.dxc.changeservice.change.features.queries.common.dtos.UserResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("UserServiceOpenfeign client adapter")
class UserServiceOpenfeignTest {

    @Test
    void given_user_id_when_user_is_found_then_client_response_is_returned() {
        UserServiceOpenfeignClient client = mock(UserServiceOpenfeignClient.class);
        UserServiceOpenfeign adapter = new UserServiceOpenfeign(client);
        UserResponse response = new UserResponse("user-1", "Saaden", "Yassin", "saaden@example.com");
        when(client.findUserById("user-1")).thenReturn(Optional.of(response));

        Optional<UserResponse> found = adapter.findUserById("user-1");

        assertThat(found).contains(response);
        verify(client).findUserById("user-1");
    }

    @Test
    void given_remote_failure_when_fallback_runs_then_empty_optional_is_returned() {
        UserServiceOpenfeign adapter = new UserServiceOpenfeign(mock(UserServiceOpenfeignClient.class));

        Optional<UserResponse> found = adapter.fallbackFindUserById("user-1", new RuntimeException("down"));

        assertThat(found).isEmpty();
    }
}
