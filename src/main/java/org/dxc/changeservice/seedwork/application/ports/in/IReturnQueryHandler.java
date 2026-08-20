package org.dxc.changeservice.seedwork.application.ports.in;

/**
 * Input port for queries that return a result.
 *
 * @param <R> result type
 * @param <Q> query type
 */
public interface IReturnQueryHandler<R, Q> {
    /**
     * Executes the query.
     *
     * @param query query parameters criteria
     * @return query result
     */
    R handle(Q query);
}
