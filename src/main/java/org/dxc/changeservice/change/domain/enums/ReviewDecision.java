package org.dxc.changeservice.change.domain.enums;

/**
 * Review decision recorded by a Team Lead or Outsourcing Manager.
 *
 * @author SAADEN Yassin
 */
public enum ReviewDecision {
    /** The reviewer approves the action or change. */
    APPROVED,

    /** The reviewer rejects the action or change. */
    REJECTED,

    /** The reviewer requires changes before approval can continue. */
    REQUEST_REWORK
}
