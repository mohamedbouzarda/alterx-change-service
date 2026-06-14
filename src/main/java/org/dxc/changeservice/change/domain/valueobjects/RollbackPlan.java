package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.IllegalValueObjectStateException;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.dxc.changeservice.seedwork.utils.StringUtils;

import java.util.Objects;
import java.util.Optional;

/**
 * Value Object representing the rollback procedure for an {@code Action}.
 *
 * <h2>Why a dedicated type instead of reusing {@code Description}?</h2>
 * {@code Description} and {@code RollbackPlan} share the same structural constraints today
 * (max {@value DomainConstraints#ROLLBACK_PLAN_MAX_LENGTH} chars, optional, free-form text),
 * but they are semantically distinct domain concepts. Using {@code Description} for rollback
 * plans would:
 * <ol>
 *   <li>Allow the compiler to silently accept {@code action.updateDescription(rollbackPlan)}
 *       without any error — a whole class of bugs invisible to type checking.</li>
 *   <li>Lock future rule divergence (e.g. "rollback plans are mandatory for CRITICAL-risk changes")
 *       into {@code Description}, polluting an unrelated concept.</li>
 * </ol>
 *
 * <h2>Optionality model</h2>
 * A {@code RollbackPlan} may be absent (the Change Lead has not provided one yet).
 * Use {@link #empty()} to represent the absent state; never pass {@code null} directly.
 * Use {@link #required(String)} when the business context mandates a value.
 *
 * <h2>Invariants</h2>
 * <ul>
 *   <li>The underlying string value, when present, is never blank and never exceeds
 *       {@value DomainConstraints#ROLLBACK_PLAN_MAX_LENGTH} characters after normalization.</li>
 *   <li>Instances are immutable.</li>
 * </ul>
 *
 * @author SAADEN Yassin
 */
public final class RollbackPlan {

    private static final int MAX_LENGTH = DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH;

    /**
     * {@code null} represents the absent / empty state.
     */
    private final String value;

    private RollbackPlan(String value) {
        this.value = value;
    }

    /**
     * Creates a {@code RollbackPlan} representing the absence of a rollback procedure.
     *
     * <p>Prefer this over passing {@code null} — it communicates intent clearly and
     * is safe to pass to any method expecting a {@code RollbackPlan}.
     *
     * @return an empty (absent) {@code RollbackPlan}
     */
    public static RollbackPlan empty() {
        return new RollbackPlan(null);
    }

    /**
     * Creates a {@code RollbackPlan} from a value string, treating blank or {@code null}
     * input as the absent state rather than an error.
     *
     * <p>Use this factory when the rollback plan is optional in the current context.
     *
     * @param value the value rollback plan string; may be {@code null} or blank
     * normalization; otherwise a present {@code RollbackPlan} containing the
     * normalized text
     * @throws InvalidValueObjectException if {@code value} is non-blank but exceeds
     *                                     {@value DomainConstraints#ROLLBACK_PLAN_MAX_LENGTH}
     *                                     characters after normalization
     */
    public static RollbackPlan of(String value) {
        if (value == null || value.isBlank()) return empty();
        String normalized = StringUtils.normalize(value);
        if (normalized == null) return empty();
        if (normalized.length() > MAX_LENGTH)
            throw new InvalidValueObjectException(DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH_EXCEEDED_MESSAGE);
        return new RollbackPlan(normalized);
    }

    /**
     * Creates a {@code RollbackPlan} from a value string, enforcing that a value is present.
     *
     * <p>Use this factory when the rollback plan is mandatory in the current context.
     *
     * @param value the value rollback plan string
     * @return a present {@code RollbackPlan} containing the normalized text
     * @throws InvalidValueObjectException if {@code value} is {@code null}, blank after
     *                                     normalization, or exceeds
     *                                     {@value DomainConstraints#ROLLBACK_PLAN_MAX_LENGTH}
     *                                     characters
     */
    public static RollbackPlan required(String value) {
        if (value == null) throw new InvalidValueObjectException(DomainConstraints.ROLLBACK_PLAN_NOT_NULL_MESSAGE);
        if (value.isBlank()) throw new InvalidValueObjectException(DomainConstraints.ROLLBACK_PLAN_NOT_BLANK_MESSAGE);
        if (value.length() > MAX_LENGTH) throw new InvalidValueObjectException(DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH_EXCEEDED_MESSAGE);
        return of(value);
    }

    /**
     * Returns the rollback plan text wrapped in an {@code Optional}.
     *
     * @return {@link Optional#empty()} if no rollback plan has been provided;
     * otherwise an {@code Optional} containing the normalized text
     */
    public Optional<String> value() {
        return Optional.ofNullable(value);
    }

    /**
     * Returns the rollback plan text as a value {@code String}.
     *
     * <p>Use only when the presence of a value is guaranteed by the calling context
     * (e.g. after a {@code !isEmpty()} guard). Prefer {@link #value()} for safe access.
     *
     * @return the normalized rollback plan text
     * @throws IllegalValueObjectStateException if this {@code RollbackPlan} is empty
     */
    public String asString() {
        if (value == null) throw new IllegalValueObjectStateException("RollbackPlan is empty.");
        return value;
    }

    /**
     * Returns {@code true} if no rollback plan has been provided.
     *
     * @return {@code true} when the underlying value is absent or blank
     */
    public boolean isEmpty() {
        return value == null || value.isBlank();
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
        if (!(o instanceof RollbackPlan that)) return false;
        return Objects.equals(value, that.value);
    }
    /**
     * Returns a hash code consistent with equality.
     *
     * @return result
     */

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    /**
     * Returns a diagnostic string representation.
     *
     * @return mapped value
     */

    @Override
    public String toString() {
        return value != null ? value : "";
    }
}
