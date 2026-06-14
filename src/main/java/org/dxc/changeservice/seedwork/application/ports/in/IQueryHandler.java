package org.dxc.changeservice.seedwork.application.ports.in;

public interface IQueryHandler<R, Q> {
    R handle(Q query);
}
