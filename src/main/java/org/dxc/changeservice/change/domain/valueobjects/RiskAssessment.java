package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;

import java.util.Objects;

/**
 * Value Object: RiskAssessment — computed from Probability × ImpactLevel.
 * <p>
 * Score matrix (5×5):
 * 1–4   → LOW      (Très faible / Faible)
 * 5–9   → MEDIUM   (Moyen)
 * 10–14 → HIGH     (Elevé)
 * 15–25 → CRITICAL (Très élevé)
 * <p>
 * This object is NEVER constructed manually by domain callers; it is always derived
 * by Change when probability or impactLevel is set.
 *
 * @author SAADEN Yassin
 */
public final class RiskAssessment {

    private final int score;
    private final RiskLevel level;

    private RiskAssessment(int score, RiskLevel level) {
        this.score = score;
        this.level = level;
    }

    /**
     * Derives a risk assessment from probability and impact values.
     *
     * @param probability probability axis value
     * @param impactLevel impact axis value
     * @return derived risk assessment
     */
    public static RiskAssessment of(Probability probability, ImpactLevel impactLevel) {
        int score = probability.weight() * impactLevel.weight();
        return new RiskAssessment(score, RiskLevel.fromScore(score));
    }

    /**
     * Returns the numeric risk score.
     *
     * @return probability weight multiplied by impact weight
     */
    public int score() {
        return score;
    }

    /**
     * Returns the risk classification derived from the score.
     *
     * @return risk level
     */
    public RiskLevel level() {
        return level;
    }
    /**
     * Compares this object with another value for equality.
     *
     * @param o o value
     * @return result
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RiskAssessment riskAssessment)) return false;
        return score == riskAssessment.score && level == riskAssessment.level;
    }
    /**
     * Returns a hash code consistent with equality.
     *
     * @return result
     */

    @Override
    public int hashCode() {
        return Objects.hash(score, level);
    }
    /**
     * Returns a diagnostic string representation.
     *
     * @return mapped value
     */

    @Override
    public String toString() {
        return "RiskAssessment{score=" + score + ", level=" + level + "}";
    }
}
