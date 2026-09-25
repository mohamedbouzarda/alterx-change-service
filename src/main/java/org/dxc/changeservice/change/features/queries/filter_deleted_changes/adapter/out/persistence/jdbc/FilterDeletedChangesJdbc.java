package org.dxc.changeservice.change.features.queries.filter_deleted_changes.adapter.out.persistence.jdbc;

import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.DeletedChangeFilter;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.dtos.DeletedChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.port.out.IFilterDeletedChanges;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.dxc.changeservice.shared.pagination.SortDirection;
import org.dxc.changeservice.shared.pagination.SortQuery;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * JDBC read adapter for Trash.
 *
 * <p>JPA's active-record SQL restriction intentionally hides deleted rows, so
 * this adapter uses parameterized SQL that explicitly selects only deleted
 * records. Sort columns are selected from a fixed whitelist.</p>
 */
@Repository
public class FilterDeletedChangesJdbc implements IFilterDeletedChanges {
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "createdAt", "c.created_at",
            "deletedAt", "c.deleted_at",
            "key", "c.change_key",
            "title", "c.title",
            "status", "c.status",
            "riskLevel", "c.risk_level",
            "riskScore", "c.risk_score"
    );
    private static final SortQuery DEFAULT_SORT = SortQuery.desc("deletedAt");
    private static final String SELECT = """
            SELECT c.id, c.change_key, c.title, c.client_campus_id, c.owner_campus_id,
                   c.status, c.risk_level, c.risk_score, c.created_at, c.deleted_at,
                   (SELECT COUNT(*) FROM actions a WHERE a.change_id = c.id AND a.is_deleted = false) AS action_count,
                   (SELECT COUNT(*) FROM attachments att WHERE att.change_id = c.id AND att.is_deleted = false) AS attachment_count
            FROM changes c
            """;

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public FilterDeletedChangesJdbc(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public PageResult<DeletedChangeSummaryResponse> filter(
            DeletedChangeFilter filter,
            String changeLeadId,
            PageQuery pageRequest
    ) {
        MapSqlParameterSource parameters = new MapSqlParameterSource("changeLeadId", changeLeadId);
        String where = whereClause(filter, parameters);
        long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM changes c " + where, parameters, Long.class);
        List<DeletedChangeSummaryResponse> content = jdbcTemplate.query(
                SELECT + where + orderBy(pageRequest) + " LIMIT :limit OFFSET :offset",
                parameters.addValue("limit", pageRequest.pageSize())
                        .addValue("offset", (long) pageRequest.pageNumber() * pageRequest.pageSize()),
                (resultSet, rowNumber) -> new DeletedChangeSummaryResponse(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("change_key"),
                        resultSet.getString("title"),
                        resultSet.getString("client_campus_id"),
                        resultSet.getString("owner_campus_id"),
                        resultSet.getString("status"),
                        resultSet.getString("risk_level"),
                        resultSet.getInt("risk_score"),
                        instant(resultSet.getTimestamp("created_at")),
                        instant(resultSet.getTimestamp("deleted_at")),
                        resultSet.getLong("action_count"),
                        resultSet.getLong("attachment_count")));
        return new PageResult<>(content, pageRequest.pageNumber(), pageRequest.pageSize(), total, appliedSorts(pageRequest));
    }

    private static String whereClause(DeletedChangeFilter filter, MapSqlParameterSource parameters) {
        StringBuilder where = new StringBuilder(" WHERE c.is_deleted = true AND c.change_lead_id = :changeLeadId");
        equal(where, parameters, "status", "c.status", filter.status());
        equal(where, parameters, "riskLevel", "c.risk_level", filter.riskLevel());
        equal(where, parameters, "probability", "c.probability", filter.probability());
        equal(where, parameters, "impactLevel", "c.impact_level", filter.impactLevel());
        equal(where, parameters, "clientCampusId", "c.client_campus_id", filter.clientCampusId());
        equal(where, parameters, "ownerCampusId", "c.owner_campus_id", filter.ownerCampusId());
        range(where, parameters, "riskScore", "c.risk_score", filter.riskScoreMin(), filter.riskScoreMax());
        range(where, parameters, "createdAt", "c.created_at", filter.createdAfter(), filter.createdBefore());
        range(where, parameters, "deletedAt", "c.deleted_at", filter.deletedAfter(), filter.deletedBefore());
        contains(where, parameters, "keyContains", "c.change_key", filter.keyContains());
        contains(where, parameters, "titleContains", "c.title", filter.titleContains());
        contains(where, parameters, "descriptionContains", "c.description", filter.descriptionContains());
        return where.toString();
    }

    private static void equal(StringBuilder where, MapSqlParameterSource parameters, String name, String column, Object value) {
        if (value != null && (!(value instanceof String string) || !string.isBlank())) {
            where.append(" AND ").append(column).append(" = :").append(name);
            parameters.addValue(name, value instanceof String string ? string.strip() : value.toString());
        }
    }

    private static void range(StringBuilder where, MapSqlParameterSource parameters, String name, String column, Object minimum, Object maximum) {
        if (minimum != null) { where.append(" AND ").append(column).append(" >= :").append(name).append("Min"); parameters.addValue(name + "Min", jdbcValue(minimum)); }
        if (maximum != null) { where.append(" AND ").append(column).append(" <= :").append(name).append("Max"); parameters.addValue(name + "Max", jdbcValue(maximum)); }
    }

    private static void contains(StringBuilder where, MapSqlParameterSource parameters, String name, String column, String value) {
        if (value != null && !value.isBlank()) { where.append(" AND LOWER(").append(column).append(") LIKE :").append(name); parameters.addValue(name, "%" + value.strip().toLowerCase() + "%"); }
    }

    private static String orderBy(PageQuery pageRequest) {
        String requestedOrder = appliedSorts(pageRequest).stream()
                .map(sort -> SORT_COLUMNS.get(sort.field()) + " " + sort.direction().name())
                .reduce((first, second) -> first + ", " + second)
                .orElseThrow();
        // An immutable tie-breaker prevents duplicate or skipped records when
        // multiple deleted Changes have the same requested sort value.
        return " ORDER BY " + requestedOrder + ", c.id ASC";
    }

    private static List<SortQuery> appliedSorts(PageQuery pageRequest) {
        List<SortQuery> sorts = pageRequest.sorts().isEmpty() ? List.of(DEFAULT_SORT) : pageRequest.sorts();
        if (sorts.stream().anyMatch(sort -> !SORT_COLUMNS.containsKey(sort.field()))) {
            throw new IllegalArgumentException("Unsupported sorts field.");
        }
        return sorts;
    }

    private static Instant instant(Timestamp timestamp) {
        return timestamp.toInstant();
    }

    private static Object jdbcValue(Object value) {
        return value instanceof Instant instant ? Timestamp.from(instant) : value;
    }
}
