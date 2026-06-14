package org.dxc.changeservice.seedwork.application.ports.in;

/**
 * Input port for commands that return a result.
 *
 * @param <R> command result type
 * @param <C> command type
 */
public interface IReturnCommandHandler<R, C> {

    /**
     * Handles the command and returns its result.
     *
     * @param command command to handle
     * @return command result
     */
    R handle(C command);
}
