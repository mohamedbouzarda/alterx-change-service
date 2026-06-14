package org.dxc.changeservice.seedwork.application.ports.in;

/**
 * Application handler for the query use case.
 */
public interface IQueryHandler<R, Q> {
    R handle(Q query);
}
