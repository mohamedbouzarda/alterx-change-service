package org.dxc.changeservice.change.features.commands.update_change.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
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
import static org.dxc.changeservice.change.features.FeatureTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.OTHER_CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.draftChange;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Update change feature")
@ExtendWith(MockitoExtension.class)
class UpdateChangeHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private UpdateChangeHandler handler;

    @Test
    void given_draft_change_when_update_change_then_fields_and_risk_are_updated() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new UpdateChangeCommand(
                change.getId(), CHANGE_LEAD_ID, "Updated title", "Updated description", "campus-2",
                Probability.VERY_LIKELY, ImpactLevel.CATASTROPHIC));

        assertThat(change.getTitle()).isEqualTo(Title.of("Updated title"));
        assertThat(change.getClientCampusId()).isEqualTo(CampusId.of("campus-2"));
        assertThat(change.getRiskAssessment().level()).isEqualTo(RiskLevel.CRITICAL);
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_update_change_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new UpdateChangeCommand(
                changeId, CHANGE_LEAD_ID, "Updated title", null, null, null, null)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_change_owned_by_another_lead_when_update_change_then_forbidden_is_thrown() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new UpdateChangeCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, "Updated title", null, null, null, null)))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_all_optional_fields_null_when_update_change_then_no_fields_are_modified() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new UpdateChangeCommand(
                change.getId(), CHANGE_LEAD_ID, null, null, null, null, null));

        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_only_probability_provided_when_update_change_then_probability_updated_with_existing_impact() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new UpdateChangeCommand(
                change.getId(), CHANGE_LEAD_ID, null, null, null, Probability.VERY_LIKELY, null));

        assertThat(change.getProbability()).isEqualTo(Probability.VERY_LIKELY);
        verify(changeRepository).save(change);
    }

    @Test
    void given_only_impact_level_provided_when_update_change_then_impact_updated_with_existing_probability() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new UpdateChangeCommand(
                change.getId(), CHANGE_LEAD_ID, null, null, null, null, ImpactLevel.CATASTROPHIC));

        assertThat(change.getImpactLevel()).isEqualTo(ImpactLevel.CATASTROPHIC);
        verify(changeRepository).save(change);
    }

    @Test
    void given_only_description_provided_when_update_change_then_description_is_updated() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new UpdateChangeCommand(
                change.getId(), CHANGE_LEAD_ID, null, "Brand new description", null, null, null));

        assertThat(change.getDescription().asString()).isEqualTo("Brand new description");
        verify(changeRepository).save(change);
    }

    @Test
    void given_only_client_campus_provided_when_update_change_then_client_campus_is_updated() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new UpdateChangeCommand(
                change.getId(), CHANGE_LEAD_ID, null, null, "campus-99", null, null));

        assertThat(change.getClientCampusId()).isEqualTo(CampusId.of("campus-99"));
        verify(changeRepository).save(change);
    }
}
