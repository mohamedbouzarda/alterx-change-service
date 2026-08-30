package org.dxc.changeservice.change.features.queries.shared.mappers;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.shared.application.mappers.ChangeProjectionToDto;
import org.dxc.changeservice.change.features.queries.shared.application.projections.ChangeDetailProjection;
import org.dxc.changeservice.change.features.queries.shared.application.projections.ChangeSummaryProjection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Change projection mapper")
class ChangeProjectionToDtoTest {

    @Test
    void given_change_summary_projection_when_mapped_then_all_fields_are_copied_to_response() {
        UUID id = UUID.randomUUID();
        ChangeSummaryProjection projection = new TestChangeSummaryProjection(
                id, "CHG-202605-0001", "Change title", "campus-1", "owner-campus-1",
                ChangeStatus.OUTSOURCING_REVIEW, RiskLevel.HIGH, 12,
                "change-lead-1", Instant.parse("2026-05-25T08:00:00Z"), 2, 1);

        ChangeSummaryResponse response = ChangeProjectionToDto.toSummaryResponse(projection);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.key()).isEqualTo("CHG-202605-0001");
        assertThat(response.ownerCampusId()).isEqualTo("owner-campus-1");
        assertThat(response.status()).isEqualTo("OUTSOURCING_REVIEW");
        assertThat(response.riskLevel()).isEqualTo("HIGH");
        assertThat(response.actionCount()).isEqualTo(2);
        assertThat(response.attachmentCount()).isEqualTo(1);
    }

    @Test
    void given_change_detail_projection_when_mapped_then_core_fields_and_counts_are_copied() {
        UUID id = UUID.randomUUID();
        ChangeDetailProjection projection = new TestChangeDetailProjection(
                id, "CHG-202605-0001", "Change title", "Change description", "campus-1", "owner-campus-1",
                ChangeStatus.TEAM_REVIEW, Probability.LIKELY, ImpactLevel.MAJOR, 12,
                RiskLevel.HIGH, "change-lead-1", Instant.parse("2026-05-25T08:00:00Z"), 2, 1);

        ChangeDetailResponse response = ChangeProjectionToDto.toDetailResponse(projection);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.key()).isEqualTo("CHG-202605-0001");
        assertThat(response.description()).isEqualTo("Change description");
        assertThat(response.ownerCampusId()).isEqualTo("owner-campus-1");
        assertThat(response.status()).isEqualTo("TEAM_REVIEW");
        assertThat(response.actionCount()).isEqualTo(2);
        assertThat(response.attachmentCount()).isEqualTo(1);
    }

    private record TestChangeSummaryProjection(
            UUID id, String changeKey, String title, String clientCampusId,
            String ownerCampusId, ChangeStatus status, RiskLevel riskLevel,
            int riskScore, String changeLeadId, Instant createdAt, long actionCount,
            long attachmentCount
    ) implements ChangeSummaryProjection {
        @Override public UUID getId() { return id; }
        @Override public String getChangeKey() { return changeKey; }
        @Override public String getTitle() { return title; }
        @Override public String getClientCampusId() { return clientCampusId; }
        @Override public String getOwnerCampusId() { return ownerCampusId; }
        @Override public ChangeStatus getStatus() { return status; }
        @Override public RiskLevel getRiskLevel() { return riskLevel; }
        @Override public int getRiskScore() { return riskScore; }
        @Override public String getChangeLeadId() { return changeLeadId; }
        @Override public Instant getCreatedAt() { return createdAt; }
        @Override public long getActionCount() { return actionCount; }
        @Override public long getAttachmentCount() { return attachmentCount; }
    }

    private record TestChangeDetailProjection(
            UUID id, String changeKey, String title, String description,
            String clientCampusId, String ownerCampusId, ChangeStatus status,
            Probability probability, ImpactLevel impactLevel, int riskScore,
            RiskLevel riskLevel, String changeLeadId, Instant createdAt,
            long actionCount, long attachmentCount
    ) implements ChangeDetailProjection {
        @Override public UUID getId() { return id; }
        @Override public String getChangeKey() { return changeKey; }
        @Override public String getTitle() { return title; }
        @Override public String getDescription() { return description; }
        @Override public String getClientCampusId() { return clientCampusId; }
        @Override public String getOwnerCampusId() { return ownerCampusId; }
        @Override public ChangeStatus getStatus() { return status; }
        @Override public Probability getProbability() { return probability; }
        @Override public ImpactLevel getImpactLevel() { return impactLevel; }
        @Override public int getRiskScore() { return riskScore; }
        @Override public RiskLevel getRiskLevel() { return riskLevel; }
        @Override public String getChangeLeadId() { return changeLeadId; }
        @Override public Instant getCreatedAt() { return createdAt; }
        @Override public long getActionCount() { return actionCount; }
        @Override public long getAttachmentCount() { return attachmentCount; }
    }
}
