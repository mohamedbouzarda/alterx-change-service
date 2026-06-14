package org.dxc.changeservice.seedwork.application.ports.in;

public interface IVoidCommandHandler<C>{
    void handle(C command);
}
