package org.dxc.changeservice.change.domain.enums;

/**
 * Probability axis of the 5x5 risk matrix used to derive a change's risk score.
 *
 * @author SAADEN Yassin
 */
public enum Probability {
    /** The risk is highly unlikely to occur. */
    IMPROBABLE(1),

    /** The risk is unlikely but possible. */
    UNLIKELY(2),

    /** The risk has a realistic chance of occurring. */
    POSSIBLE(3),

    /** The risk is likely to occur. */
    LIKELY(4),

    /** The risk is expected unless mitigated. */
    VERY_LIKELY(5);

    private final int weight;

    Probability(int weight) {
        this.weight = weight;
    }

    /**
     * Returns the numeric probability weight used in the risk score calculation.
     *
     * @return a value from 1 to 5
     */
    public int weight() {
        return weight;
    }
}
