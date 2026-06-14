package org.dxc.changeservice.seedwork.application.ports.in;

public interface IReturnCommandHandler<R,C>{
    R handle(C command);
}
