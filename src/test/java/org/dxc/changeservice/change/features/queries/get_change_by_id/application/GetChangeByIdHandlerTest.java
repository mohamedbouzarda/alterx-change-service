package org.dxc.changeservice.change.features.queries.get_change_by_id.application;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeDetailQuery;
import org.dxc.changeservice.change.features.queries.shared.application.projections.ChangeDetailProjection;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@DisplayName("Get change by id feature")
@ExtendWith(MockitoExtension.class)
class GetChangeByIdHandlerTest {

    @Mock
    private IChangeDetailQuery changeDetailQuery;

    @InjectMocks
    private GetChangeByIdHandler handler;

    @Test
    void given_existing_change_when_get_by_id_then_detail_response_is_returned() {
        UUID changeId = UUID.randomUUID();
        when(changeDetailQuery.findById(changeId)).thenReturn(Optional.of(detailProjection(changeId)));

        ChangeDetailResponse response = handler.handle(new GetChangeByIdQuery(changeId));

        assertThat(response.id()).isEqualTo(changeId);
        assertThat(response.changeLeadId()).isEqualTo("change-lead-1");
        assertThat(response.actionCount()).isEqualTo(2);
        assertThat(response.attachmentCount()).isEqualTo(1);
    }

    @Test
    void given_missing_change_when_get_by_id_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeDetailQuery.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new GetChangeByIdQuery(changeId)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static ChangeDetailProjection detailProjection(UUID changeId) {
        return new TestChangeDetailProjection(changeId);
    }

    private record TestChangeDetailProjection(UUID id) implements ChangeDetailProjection {
        @Override public UUID getId() { return id; }
        @Override public String getChangeKey() { return "CHG-202605-0001"; }
        @Override public String getTitle() { return "Change title"; }
        @Override public String getDescription() { return "Change description"; }
        @Override public String getClientCampusId() { return "campus-1"; }
        @Override public String getOwnerCampusId() { return "owner-campus-1"; }
        @Override public ChangeStatus getStatus() { return ChangeStatus.DRAFT; }
        @Override public Probability getProbability() { return Probability.POSSIBLE; }
        @Override public ImpactLevel getImpactLevel() { return ImpactLevel.MODERATE; }
        @Override public int getRiskScore() { return 9; }
        @Override public RiskLevel getRiskLevel() { return RiskLevel.MEDIUM; }
        @Override public String getChangeLeadId() { return "change-lead-1"; }
        @Override public Instant getCreatedAt() { return Instant.parse("2026-05-25T08:00:00Z"); }
        @Override public long getActionCount() { return 2; }
        @Override public long getAttachmentCount() { return 1; }
    }
}
