package org.dxc.changeservice.change.domain.enums;

/**
 * Derived risk classification computed from the 5x5 criticality matrix.
 *
 * Score thresholds (probability.weight × impact.weight):
 *   1–4   → LOW      (green  — Très faible / Faible)
 *   5–9   → MEDIUM   (yellow — Moyen)
 *   10–14 → HIGH     (orange — Elevé)
 *   15–25 → CRITICAL (red    — Très élevé)
 *
 * @author SAADEN Yassin
 */
public enum RiskLevel {
    /** Score from 1 to 4. */
    LOW,

    /** Score from 5 to 9. */
    MEDIUM,

    /** Score from 10 to 14. */
    HIGH,

    /** Score from 15 to 25. */
    CRITICAL;

    /**
     * Maps a numeric risk score to the corresponding risk classification.
     *
     * @param score probability weight multiplied by impact weight
     * @return the derived risk level
     */
    public static RiskLevel fromScore(int score) {
        if (score <= 4)  return LOW;
        if (score <= 9)  return MEDIUM;
        if (score <= 14) return HIGH;
        return CRITICAL;
    }
}
