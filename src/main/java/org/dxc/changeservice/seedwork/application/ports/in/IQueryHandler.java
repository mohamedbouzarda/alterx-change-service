package org.dxc.changeservice.seedwork.application.ports.in;

/**
 * Defines an application boundary for a query that returns a result.
 *
 * @param <R> result type
 * @param <Q> query type
 */
public interface IQueryHandler<R, Q> {
    /**
     * Executes the query.
     *
     * @param query query criteria
     * @return query result
     */
    R handle(Q query);
}
