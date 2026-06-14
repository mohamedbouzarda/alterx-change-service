package org.dxc.changeservice.change.features.queries.get_change_by_key.application;

/**
 * Query: fetch the full detail of one Change by its human-readable key.
 *
 * @param key "CHG-202604-0001"
 *
 * @author SAADEN Yassin
 */
public record GetChangeByKeyQuery(String key) {}