package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.shared.domain.exceptions.DuplicateEntityException;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.action;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.reconstitutedAction;

@DisplayName("ActionCollection value object")
class ActionCollectionTest {

    @Test
    void given_actions_when_collection_is_created_then_order_and_lookup_are_available() {
        Action first = action("First");
        Action second = action("Second");

        ActionCollection collection = ActionCollection.of(first, second);

        assertThat(collection.size()).isEqualTo(2);
        assertThat(collection.areDone()).isFalse();
        assertThat(collection.findById(first.getId())).contains(first);
        assertThat(collection.toUnmodifiableList()).containsExactly(first, second);
    }

    @Test
    void given_duplicate_action_id_when_collection_is_created_then_duplicate_entity_exception_is_thrown() {
        UUID id = UUID.randomUUID();
        Action first = reconstitutedAction(id, ActionStatus.DRAFT);
        Action duplicate = reconstitutedAction(id, ActionStatus.DRAFT);

        assertThatThrownBy(() -> ActionCollection.of(first, duplicate))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("Action");
    }

    @Test
    void given_action_collection_when_null_action_is_added_then_invalid_value_object_exception_is_thrown() {
        ActionCollection collection = ActionCollection.empty();

        assertThatThrownBy(() -> collection.add((Action) null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage("Action must not be null.");
    }

    @Test
    void given_action_collection_when_duplicate_action_is_added_then_duplicate_entity_exception_is_thrown() {
        Action action = action("Duplicate");
        ActionCollection collection = ActionCollection.of(action);

        assertThatThrownBy(() -> collection.add(action))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("Action");
    }

    @Test
    void given_bulk_add_contains_duplicate_when_added_then_collection_is_not_partially_modified() {
        Action existing = action("Existing");
        Action valid = action("Valid");
        ActionCollection collection = ActionCollection.of(existing);

        assertThatThrownBy(() -> collection.add(valid, existing))
                .isInstanceOf(DuplicateEntityException.class);
        assertThat(collection.toUnmodifiableList()).containsExactly(existing);
    }

    @Test
    void given_null_action_array_when_collection_is_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> ActionCollection.of((Action[]) null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage("Action list must not be null.");

        assertThatThrownBy(() -> ActionCollection.of((Action) null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage("Action must not be null.");
    }

    @Test
    void given_action_collection_when_action_is_removed_then_it_is_no_longer_found() {
        Action action = action("Removable");
        ActionCollection collection = ActionCollection.of(action);

        collection.remove(action);

        assertThat(collection.isEmpty()).isTrue();
        assertThat(collection.findById(action.getId())).isEmpty();
    }

    @Test
    void given_null_action_input_when_remove_then_invalid_value_object_exception_is_thrown() {
        ActionCollection collection = ActionCollection.of(action("Action"));

        assertThatThrownBy(() -> collection.remove((Action[]) null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage("Action must not be null.");

        assertThatThrownBy(() -> collection.remove((Action) null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage("Action must not be null.");
    }

    @Test
    void given_non_empty_action_collection_when_queries_are_called_then_size_list_and_lookup_are_consistent() {
        Action first = action("First");
        Action second = action("Second");
        Action third = action("Third");
        ActionCollection collection = ActionCollection.of(first);

        collection.add(second);
        var actions = collection.toUnmodifiableList();

        assertThat(collection.isEmpty()).isFalse();
        assertThat(collection.size()).isEqualTo(2);
        assertThat(collection.findById(second.getId())).contains(second);
        assertThat(actions).containsExactly(first, second);
        assertThatThrownBy(() -> actions.add(third))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void given_actions_with_same_status_when_business_gate_is_checked_then_matching_status_returns_true() {
        assertThat(collectionWith(ActionStatus.READY_FOR_EXECUTION).areReadyForExecution()).isTrue();
        assertThat(collectionWith(ActionStatus.DONE).areDone()).isTrue();
    }

    @Test
    void given_empty_action_collection_when_status_query_is_called_then_false_is_returned() {
        ActionCollection collection = ActionCollection.empty();

        assertThat(collection.areReadyForExecution()).isFalse();
        assertThat(collection.areDone()).isFalse();
    }

    @Test
    void given_actions_with_mixed_statuses_when_status_query_is_called_then_false_is_returned() {
        ActionCollection collection = ActionCollection.of(
                reconstitutedAction(UUID.randomUUID(), ActionStatus.DRAFT),
                reconstitutedAction(UUID.randomUUID(), ActionStatus.DONE)
        );

        assertThat(collection.areReadyForExecution()).isFalse();
        assertThat(collection.areDone()).isFalse();
    }

    private static ActionCollection collectionWith(ActionStatus status) {
        return ActionCollection.of(
                reconstitutedAction(UUID.randomUUID(), status),
                reconstitutedAction(UUID.randomUUID(), status)
        );
    }
}
