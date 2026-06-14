package org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CollectionSynchronizer persistence utility")
class CollectionSynchronizerTest {

    @Test
    void given_existing_new_and_removed_items_when_synchronized_then_collection_is_updated_in_place() {
        UUID existingId = UUID.randomUUID();
        UUID removedId = UUID.randomUUID();
        UUID newId = UUID.randomUUID();
        List<JpaItem> jpaItems = new ArrayList<>(List.of(
                new JpaItem(existingId, "old"),
                new JpaItem(removedId, "removed")
        ));
        List<DomainItem> domainItems = List.of(
                new DomainItem(existingId, "updated"),
                new DomainItem(newId, "new")
        );

        CollectionSynchronizer.synchronize(
                jpaItems,
                domainItems,
                JpaItem::id,
                DomainItem::id,
                (domain, jpa) -> jpa.name = domain.name(),
                domain -> new JpaItem(domain.id(), domain.name())
        );

        assertThat(jpaItems)
                .extracting(JpaItem::id)
                .containsExactlyInAnyOrder(existingId, newId);
        assertThat(jpaItems)
                .filteredOn(item -> item.id().equals(existingId))
                .singleElement()
                .extracting(JpaItem::name)
                .isEqualTo("updated");
    }

    @Test
    void given_empty_domain_collection_when_synchronized_then_all_jpa_items_are_removed() {
        List<JpaItem> jpaItems = new ArrayList<>(List.of(
                new JpaItem(UUID.randomUUID(), "first"),
                new JpaItem(UUID.randomUUID(), "second")
        ));

        CollectionSynchronizer.synchronize(
                jpaItems,
                List.<DomainItem>of(),
                JpaItem::id,
                DomainItem::id,
                (domain, jpa) -> jpa.name = domain.name(),
                domain -> new JpaItem(domain.id(), domain.name())
        );

        assertThat(jpaItems).isEmpty();
    }

    @Test
    void given_empty_jpa_collection_when_synchronized_then_domain_items_are_created() {
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        List<JpaItem> jpaItems = new ArrayList<>();

        CollectionSynchronizer.synchronize(
                jpaItems,
                List.of(new DomainItem(firstId, "first"), new DomainItem(secondId, "second")),
                JpaItem::id,
                DomainItem::id,
                (domain, jpa) -> jpa.name = domain.name(),
                domain -> new JpaItem(domain.id(), domain.name())
        );

        assertThat(jpaItems)
                .extracting(JpaItem::id)
                .containsExactlyInAnyOrder(firstId, secondId);
    }

    private record DomainItem(UUID id, String name) {
    }

    private static final class JpaItem {
        private final UUID id;
        private String name;

        private JpaItem(UUID id, String name) {
            this.id = id;
            this.name = name;
        }

        private UUID id() {
            return id;
        }

        private String name() {
            return name;
        }
    }
}
