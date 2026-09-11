package org.dxc.changeservice.change.features.queries.get_attachment_by_id.application;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GetAttachmentByIdQuery application criteria")
class GetAttachmentByIdQueryTest {

    @Test
    void given_valid_arguments_when_instantiated_then_accessors_return_values() {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();

        GetAttachmentByIdQuery query = new GetAttachmentByIdQuery(changeId, attachmentId);

        assertThat(query.changeId()).isEqualTo(changeId);
        assertThat(query.attachmentId()).isEqualTo(attachmentId);
    }
}
