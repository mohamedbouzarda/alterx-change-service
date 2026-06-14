package org.dxc.changeservice.change.domain.enums;

/**
 * Impact axis of the 5x5 risk matrix used to derive a change's risk score.
 *
 * @author SAADEN Yassin
 */
public enum ImpactLevel {
    /** Minimal business or technical impact. */
    INSIGNIFICANT(1),

    /** Low impact with limited disruption. */
    MINOR(2),

    /** Noticeable impact requiring coordination. */
    MODERATE(3),

    /** High impact with significant operational exposure. */
    MAJOR(4),

    /** Maximum impact with severe operational exposure. */
    CATASTROPHIC(5);

    private final int weight;

    ImpactLevel(int weight) {
        this.weight = weight;
    }

    /**
     * Returns the numeric impact weight used in the risk score calculation.
     *
     * @return a value from 1 to 5
     */
    public int weight() {
        return weight;
    }
}
