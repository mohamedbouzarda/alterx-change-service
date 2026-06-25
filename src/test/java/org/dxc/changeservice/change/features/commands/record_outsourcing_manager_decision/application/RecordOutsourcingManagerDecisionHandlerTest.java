package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.action;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.outsourcingReviewChangeWithApprovedAction;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Record Outsourcing Manager decision feature")
@ExtendWith(MockitoExtension.class)
class RecordOutsourcingManagerDecisionHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private RecordOutsourcingManagerDecisionHandler handler;

    @Test
    void given_outsourcing_review_change_when_outsourcing_approves_then_change_awaits_scheduling() {
        Action action = action("Outsourcing action");
        Change change = outsourcingReviewChangeWithApprovedAction(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new RecordOutsourcingManagerDecisionCommand(change.getId(), ReviewDecision.APPROVED, "Approved"));

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.AWAITING_SCHEDULING);
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_record_outsourcing_decision_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new RecordOutsourcingManagerDecisionCommand(
                changeId, ReviewDecision.APPROVED, "Approved")))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }
}
