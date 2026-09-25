package org.dxc.changeservice.change.features.commands.add_action.application.port.out;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;

/**
 * Output port: generates the next sequential ActionKey for a Change.
 */
public interface ISequenceActionKeyGenerator {
    ActionKey nextKey(ChangeKey changeKey);
}
