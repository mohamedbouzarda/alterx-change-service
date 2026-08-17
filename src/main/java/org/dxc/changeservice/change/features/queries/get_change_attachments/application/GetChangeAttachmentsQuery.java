package org.dxc.changeservice.change.features.queries.get_change_attachments.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

import java.util.UUID;

/**
 * Query for the attachment metadata belonging to one Change.
 */
public record GetChangeAttachmentsQuery(UUID changeId, PageQuery pageRequest) {
}
