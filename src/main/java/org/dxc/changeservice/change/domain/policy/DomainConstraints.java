package org.dxc.changeservice.change.domain.policy;

/**
 * Central namespace for validation limits, regular expressions, and error
 * messages used by the change domain model.
 *
 * <p>The class is intentionally non-instantiable and contains no behavior.
 * Keeping these constants in the domain layer lets value objects enforce their
 * own invariants without depending on framework validation annotations.</p>
 *
 * @author SAADEN Yassin
 */
public final class DomainConstraints {

    private DomainConstraints() {
        throw new AssertionError("DomainConstraints is a constants namespace and must not be instantiated.");
    }

    // =========================================================================
    // Change — ChangeId
    // =========================================================================

    public static final String CHANGE_ID_NOT_BLANK_MESSAGE = "Change ID must not be blank.";

    public static final String CHANGE_ID_NOT_NULL_MESSAGE = "Change ID must not be null.";

    // =========================================================================
    // Change — ChangeKey
    // =========================================================================

    public static final String CHANGE_KEY_PATTERN = "^CHG-\\d{6}-\\d{4}$";

    public static final String CHANGE_KEY_PATTERN_UNMATCHED_MESSAGE = "Invalid Change Key format. Expected CHG-YYYYMM-NNNN";

    public static final String CHANGE_KEY_NOT_BLANK_MESSAGE = "Change Key must not be blank.";

    public static final String CHANGE_KEY_NOT_NULL_MESSAGE = "Change Key must not be null.";

    // =========================================================================
    // Change — ChangeKey
    // =========================================================================

    public static final String CHANGE_LEAD_ID_NOT_BLANK_MESSAGE = "Change Lead ID must not be blank.";

    public static final String CHANGE_LEAD_ID_NOT_NULL_MESSAGE = "Change Lead ID must not be null.";

    // =========================================================================
    // Change — Probability
    // =========================================================================

    public static final String PROBABILITY_NOT_NULL_MESSAGE = "Probability must not be null.";

    // =========================================================================
    // Change — ImpactLevel
    // =========================================================================

    public static final String IMPACT_LEVEL_NOT_NULL_MESSAGE = "Impact Level must not be null.";

    // =========================================================================
    // REVIEW_ASSIGNMENT — TeamLeadId
    // =========================================================================
    public static final String TEAM_LEAD_ID_NOT_BLANK_MESSAGE = "Team Lead ID must not be blank.";

    public static final String TEAM_LEAD_ID_NOT_NULL_MESSAGE = "Team Lead ID must not be null.";

    // =========================================================================
    // REVIEW_ASSIGNMENT — Decision
    // =========================================================================
    public static final String DECISION_NOT_BLANK_MESSAGE = "Decision must not be blank.";

    public static final String DECISION_NOT_NULL_MESSAGE = "Decision must not be null.";

    // =========================================================================
    // REVIEW_ASSIGNMENT — Justification
    // =========================================================================
    public static final String JUSTIFICATION_NOT_BLANK_MESSAGE = "Justification must not be blank.";

    public static final String JUSTIFICATION_NOT_NULL_MESSAGE = "Justification must not be null.";

    // =========================================================================
    // Change — Title / Action — Title
    // =========================================================================

    public static final int TITLE_MAX_LENGTH = 200;

    public static final String TITLE_MAX_LENGTH_EXCEEDED_MESSAGE = "Title exceeds maximum length of " + TITLE_MAX_LENGTH + " characters.";

    public static final String TITLE_NOT_BLANK_MESSAGE = "Title must not be blank.";

    public static final String TITLE_NOT_NULL_MESSAGE = "Title must not be null.";

    public static final String TITLE_PATTERN = "^[^<>&\\p{Cntrl}]{1," + TITLE_MAX_LENGTH + "}$";

    public static final String TITLE_PATTERN_UNMATCHED_MESSAGE =
            "Title must be 1–" + TITLE_MAX_LENGTH + " characters and must not contain HTML injection characters (< > &) or control characters.";

    // =========================================================================
    // Change — Description / Action — Description
    // =========================================================================

    public static final int DESCRIPTION_MAX_LENGTH = 4000;

    public static final String DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE = "Description exceeds maximum length of " + DESCRIPTION_MAX_LENGTH + " characters.";

    public static final String DESCRIPTION_NOT_BLANK_MESSAGE = "Description must not be blank.";

    public static final String DESCRIPTION_NOT_NULL_MESSAGE = "Description must not be null.";

    // =========================================================================
    // Action — RollbackPlan
    // =========================================================================

    public static final int ROLLBACK_PLAN_MAX_LENGTH = 4000;

    public static final String ROLLBACK_PLAN_MAX_LENGTH_EXCEEDED_MESSAGE = "Rollback plan exceeds maximum length of " + ROLLBACK_PLAN_MAX_LENGTH + " characters.";

    public static final String ROLLBACK_PLAN_NOT_BLANK_MESSAGE = "Rollback plan must not be blank.";

    public static final String ROLLBACK_PLAN_NOT_NULL_MESSAGE = "Rollback plan must not be null.";

    // =========================================================================
    // Attachment — Name
    // =========================================================================

    public static final int ATTACHMENT_NAME_MAX_LENGTH = 255;

    public static final String ATTACHMENT_NAME_MAX_LENGTH_EXCEEDED_MESSAGE = "Attachment name exceeds maximum length of " + ATTACHMENT_NAME_MAX_LENGTH + " characters.";

    public static final String ATTACHMENT_NAME_PATTERN =
            "^[\\p{L}\\p{N}][\\p{L}\\p{N} .\\-_]{0," + ATTACHMENT_NAME_MAX_LENGTH + "}$";

    public static final String ATTACHMENT_NAME_PATTERN_UNMATCHED_MESSAGE =
            "Attachment name must start with a letter or digit, be 1–" + ATTACHMENT_NAME_MAX_LENGTH + " characters long, "
                    + "and contain only letters, digits, spaces, dots, hyphens, or underscores.";

    public static final String ATTACHMENT_NAME_NOT_NULL_MESSAGE = "Attachment name must not be null.";

    public static final String ATTACHMENT_NAME_NOT_BLANK_MESSAGE = "Attachment name must not be blank.";

    // =========================================================================
    // Attachment — Extension
    // =========================================================================

    public static final int ATTACHMENT_EXTENSION_MAX_LENGTH = 10;

    public static final String ATTACHMENT_EXTENSION_MAX_LENGTH_EXCEEDED_MESSAGE = "Attachment extension exceeds maximum length of " + ATTACHMENT_EXTENSION_MAX_LENGTH + " characters.";

    public static final String ATTACHMENT_EXTENSION_PATTERN = "^[a-zA-Z0-9]{1," + ATTACHMENT_EXTENSION_MAX_LENGTH + "}$";

    public static final String ATTACHMENT_EXTENSION_PATTERN_UNMATCHED_MESSAGE =
            "Extension must be 1–" + ATTACHMENT_EXTENSION_MAX_LENGTH + " alphanumeric characters with no dots, slashes, or spaces.";

    public static final String ATTACHMENT_EXTENSION_NOT_NULL_MESSAGE = "Attachment extension must not be null.";

    public static final String ATTACHMENT_EXTENSION_NOT_BLANK_MESSAGE = "Attachment extension must not be blank.";

}
