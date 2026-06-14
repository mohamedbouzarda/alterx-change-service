package org.dxc.changeservice.change.features.queries.get_change_by_id.application;

import java.util.UUID;

 /**
 * Query: fetch the full detail of one Change by id.
 *
 * @param changeId change aggregate identifier
 * @author SAADEN Yassin
 */
public record GetChangeByIdQuery(UUID changeId) {}
