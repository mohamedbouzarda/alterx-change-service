package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullImpactLevel;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullProbability;

@DisplayName("RiskAssessment value object")
class RiskAssessmentTest {

    @Test
    void given_probability_and_impact_when_risk_assessment_is_created_then_score_and_level_are_derived() {
        assertThat(RiskAssessment.of(Probability.IMPROBABLE, ImpactLevel.MINOR))
                .satisfies(risk -> {
                    assertThat(risk.score()).isEqualTo(2);
                    assertThat(risk.level()).isEqualTo(RiskLevel.LOW);
                });
        assertThat(RiskAssessment.of(Probability.POSSIBLE, ImpactLevel.MODERATE).level()).isEqualTo(RiskLevel.MEDIUM);
        assertThat(RiskAssessment.of(Probability.LIKELY, ImpactLevel.MODERATE).level()).isEqualTo(RiskLevel.HIGH);
        assertThat(RiskAssessment.of(Probability.VERY_LIKELY, ImpactLevel.CATASTROPHIC).level()).isEqualTo(RiskLevel.CRITICAL);
    }

    @Test
    void given_same_probability_and_impact_when_compared_then_value_object_equality_uses_score_and_level() {
        RiskAssessment risk = RiskAssessment.of(Probability.POSSIBLE, ImpactLevel.MODERATE);
        RiskAssessment expected = RiskAssessment.of(Probability.POSSIBLE, ImpactLevel.MODERATE);

        assertThat(risk)
                .isEqualTo(expected)
                .hasSameHashCodeAs(expected);
    }

    @Test
    void given_different_risk_assessments_when_compared_then_they_are_not_equal() {
        RiskAssessment risk = RiskAssessment.of(Probability.POSSIBLE, ImpactLevel.MODERATE);

        assertThat(risk)
                .isNotEqualTo(RiskAssessment.of(Probability.LIKELY, ImpactLevel.MODERATE))
                .isNotEqualTo("MEDIUM");
    }

    @Test
    void given_null_probability_or_impact_when_risk_assessment_is_created_then_null_pointer_exception_is_thrown() {
        assertThatNullPointerException()
                .isThrownBy(() -> RiskAssessment.of(nullProbability(), ImpactLevel.MAJOR));
        assertThatNullPointerException()
                .isThrownBy(() -> RiskAssessment.of(Probability.POSSIBLE, nullImpactLevel()));
    }
}
