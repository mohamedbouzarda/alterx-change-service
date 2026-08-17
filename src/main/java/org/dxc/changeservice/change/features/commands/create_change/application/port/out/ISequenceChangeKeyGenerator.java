package org.dxc.changeservice.change.features.commands.create_change.application.port.out;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;

/** Output port: generates the next unique CHG-YYYYMM-NNNN key.
 *
 */
public interface ISequenceChangeKeyGenerator {
    ChangeKey nextKey();
}