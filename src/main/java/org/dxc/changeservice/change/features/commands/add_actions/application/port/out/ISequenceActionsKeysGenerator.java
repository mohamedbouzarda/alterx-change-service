package org.dxc.changeservice.change.features.commands.add_actions.application.port.out;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;

import java.util.List;

/**
 * Output port: generates contiguous blocks of sequential ActionKeys for bulk actions added to a Change.
 */
public interface ISequenceActionsKeysGenerator {

    /**
     * Generates a contiguous block of sequential ActionKeys for the given ChangeKey.
     *
     * @param changeKey the parent change key
     * @param count the number of sequential keys to generate
     * @return the list of generated ActionKeys
     */
    List<ActionKey> nextKeys(ChangeKey changeKey, int count);
}
