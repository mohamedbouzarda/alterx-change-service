package org.dxc.changeservice.seedwork.application.ports.in;

/**
 * Input port for commands that complete without returning a result.
 *
 * @param <C> command type
 */
public interface IVoidCommandHandler<C> {

    /**
     * Handles the command.
     *
     * @param command command to handle
     */
    void handle(C command);
}
