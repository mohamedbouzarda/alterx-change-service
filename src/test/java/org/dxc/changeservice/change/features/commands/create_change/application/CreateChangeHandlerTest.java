package org.dxc.changeservice.change.features.commands.create_change.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.features.commands.create_change.application.port.out.ISequenceChangeKeyGenerator;
import org.dxc.changeservice.change.features.commands.create_change.application.port.out.CampusLookupResult;
import org.dxc.changeservice.change.features.commands.create_change.application.port.out.ICampusExistenceQuery;
import org.dxc.changeservice.shared.application.exceptions.DependencyUnavailableException;
import org.dxc.changeservice.shared.application.exceptions.DuplicateResourceException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.CHANGE_LEAD_ID;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Create change feature")
@ExtendWith(MockitoExtension.class)
class CreateChangeHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private ISequenceChangeKeyGenerator keyGenerator;

    @Mock
    private IEventPublisher eventPublisher;

    @Mock
    private ICampusExistenceQuery campusExistenceQuery;

    @InjectMocks
    private CreateChangeHandler handler;

    @Test
    void given_unique_generated_key_when_create_change_then_change_is_saved_and_created_event_is_published() {
        ChangeKey key = ChangeKey.of("CHG-202605-0002");
        when(campusExistenceQuery.findCampus("campus-1")).thenReturn(CampusLookupResult.EXISTS);
        when(keyGenerator.nextKey()).thenReturn(key);
        when(changeRepository.existsByKey(key)).thenReturn(false);

        CreateChangeResult result = handler.handle(new CreateChangeCommand(
                CHANGE_LEAD_ID, "owner-campus-1", "New change", "New description", "campus-1",
                Probability.POSSIBLE, ImpactLevel.MAJOR));

        ArgumentCaptor<Change> changeCaptor = ArgumentCaptor.forClass(Change.class);
        verify(changeRepository).save(changeCaptor.capture());
        assertThat(result.changeId()).isEqualTo(changeCaptor.getValue().getId());
        assertThat(result.changeKey()).isEqualTo(key.value());
        assertThat(changeCaptor.getValue().getKey()).isEqualTo(key);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_generated_key_already_exists_when_create_change_then_duplicate_resource_is_thrown() {
        ChangeKey key = ChangeKey.of("CHG-202605-0002");
        when(campusExistenceQuery.findCampus("campus-1")).thenReturn(CampusLookupResult.EXISTS);
        when(keyGenerator.nextKey()).thenReturn(key);
        when(changeRepository.existsByKey(key)).thenReturn(true);

        assertThatThrownBy(() -> handler.handle(new CreateChangeCommand(
                CHANGE_LEAD_ID, "owner-campus-1", "New change", "New description", "campus-1",
                Probability.POSSIBLE, ImpactLevel.MAJOR)))
                .isInstanceOf(DuplicateResourceException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_unknown_client_campus_when_create_change_then_not_found_is_thrown_without_allocating_key() {
        when(campusExistenceQuery.findCampus("missing-campus")).thenReturn(CampusLookupResult.NOT_FOUND);

        assertThatThrownBy(() -> handler.handle(new CreateChangeCommand(
                CHANGE_LEAD_ID, "owner-campus-1", "New change", "New description", "missing-campus",
                Probability.POSSIBLE, ImpactLevel.MAJOR)))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(keyGenerator, changeRepository, eventPublisher);
    }

    @Test
    void given_org_service_unavailable_when_create_change_then_creation_fails_closed_without_allocating_key() {
        when(campusExistenceQuery.findCampus("campus-1")).thenReturn(CampusLookupResult.UNAVAILABLE);

        assertThatThrownBy(() -> handler.handle(new CreateChangeCommand(
                CHANGE_LEAD_ID, "owner-campus-1", "New change", "New description", "campus-1",
                Probability.POSSIBLE, ImpactLevel.MAJOR)))
                .isInstanceOf(DependencyUnavailableException.class);

        verifyNoInteractions(keyGenerator, changeRepository, eventPublisher);
    }
}
