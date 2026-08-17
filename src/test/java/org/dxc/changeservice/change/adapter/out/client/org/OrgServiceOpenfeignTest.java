package org.dxc.changeservice.change.adapter.out.client.org;

import feign.FeignException;
import org.dxc.changeservice.change.features.commands.create_change.application.port.out.CampusLookupResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;

@DisplayName("Org Service OpenFeign adapter")
@ExtendWith(MockitoExtension.class)
class OrgServiceOpenfeignTest {

    @Mock
    private OrgServiceOpenfeignClient client;

    @InjectMocks
    private OrgServiceOpenfeign adapter;

    @Test
    void given_existing_campus_when_lookup_then_exists_is_returned() {
        doNothing().when(client).campusExists("campus-1");

        CampusLookupResult result = adapter.findCampus("campus-1");

        assertThat(result).isEqualTo(CampusLookupResult.EXISTS);
    }

    @Test
    void given_missing_campus_when_lookup_then_not_found_is_returned() {
        doThrow(FeignException.NotFound.class).when(client).campusExists("missing-campus");

        CampusLookupResult result = adapter.findCampus("missing-campus");

        assertThat(result).isEqualTo(CampusLookupResult.NOT_FOUND);
    }

    @Test
    void given_dependency_failure_when_fallback_then_unavailable_is_returned() {
        CampusLookupResult result = adapter.fallbackFindCampus("campus-1", new IllegalStateException());

        assertThat(result).isEqualTo(CampusLookupResult.UNAVAILABLE);
    }
}
