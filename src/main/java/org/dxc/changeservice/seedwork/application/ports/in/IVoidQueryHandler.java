package org.dxc.changeservice.seedwork.application.ports.in;

/**
 * Input port for queries that complete without returning a result.
 *
 * @param <Q> query type
 */
public interface IVoidQueryHandler<Q> {
    /**
     * Executes the query.
     *
     * @param query query parameters criteria
     */
    void handle(Q query);
}
