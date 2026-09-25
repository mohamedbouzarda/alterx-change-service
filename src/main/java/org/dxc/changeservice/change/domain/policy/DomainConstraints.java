package org.dxc.changeservice.change.domain.policy;

/**
 * Validation limits, formats, and stable error messages owned by the change domain.
 *
 * <p>Value objects use these constants so their invariants remain framework-free.
 * Web validation may reuse the messages, but it does not define the domain rules.</p>
 *
 */
public final class DomainConstraints {

    private DomainConstraints() {
        throw new AssertionError("DomainConstraints is a constants namespace and must not be instantiated.");
    }

    // Change identity
    public static final String CHANGE_ID_NOT_BLANK_MESSAGE = "Change ID must not be blank.";
    public static final String CHANGE_ID_NOT_NULL_MESSAGE = "Change ID must not be null.";
    public static final int CAMPUS_ID_MAX_LENGTH = 255;
    public static final String CAMPUS_ID_NOT_BLANK_MESSAGE =
            "Campus ID must not be blank.";
    public static final String CAMPUS_ID_NOT_NULL_MESSAGE =
            "Campus ID must not be null.";
    public static final String CAMPUS_ID_MAX_LENGTH_EXCEEDED_MESSAGE =
            "Campus ID exceeds maximum length of "
                    + CAMPUS_ID_MAX_LENGTH + " characters.";

    /**
     * Format: {@code CHG-YYYYMM-NNNN}.
     */
    public static final String CHANGE_KEY_PATTERN = "^CHG-\\d{6}-\\d{4}$";
    public static final int CHANGE_KEY_MAX_LENGTH = 15;
    public static final String CHANGE_KEY_PATTERN_UNMATCHED_MESSAGE =
            "Invalid Change Key format. Expected CHG-YYYYMM-NNNN";
    public static final String CHANGE_KEY_MAX_LENGTH_EXCEEDED_MESSAGE =
            "Change Key exceeds maximum length of "
                    + CHANGE_KEY_MAX_LENGTH + " characters.";
    public static final String CHANGE_KEY_NOT_BLANK_MESSAGE = "Change Key must not be blank.";
    public static final String CHANGE_KEY_NOT_NULL_MESSAGE = "Change Key must not be null.";

    /**
     * Format: {@code CHG-YYYYMM-NNNN-ACT-01} (or {@code CHG-YYYYMM-NNNN-ACT-NN}).
     * Automatically derives from {@link #CHANGE_KEY_PATTERN}.
     */
    public static final String ACTION_KEY_PATTERN =
            CHANGE_KEY_PATTERN.replace("$", "") + "-(ACT-)?\\d{2,}$";
    public static final int ACTION_KEY_MAX_LENGTH = 30;
    public static final String ACTION_KEY_PATTERN_UNMATCHED_MESSAGE =
            "Invalid Action Key format. Expected CHG-YYYYMM-NNNN-ACT-01";
    public static final String ACTION_KEY_MAX_LENGTH_EXCEEDED_MESSAGE =
            "Action Key exceeds maximum length of "
                    + ACTION_KEY_MAX_LENGTH + " characters.";
    public static final String ACTION_KEY_NOT_BLANK_MESSAGE = "Action Key must not be blank.";
    public static final String ACTION_KEY_NOT_NULL_MESSAGE = "Action Key must not be null.";


    // Cross-service user identities
    public static final String CHANGE_LEAD_ID_NOT_BLANK_MESSAGE = "Change Lead ID must not be blank.";
    public static final String CHANGE_LEAD_ID_NOT_NULL_MESSAGE = "Change Lead ID must not be null.";
    public static final String TEAM_LEAD_ID_NOT_BLANK_MESSAGE = "Team Lead ID must not be blank.";
    public static final String TEAM_LEAD_ID_NOT_NULL_MESSAGE = "Team Lead ID must not be null.";
    public static final String PREVIOUS_ASSIGNMENT_ID_NOT_NULL_MESSAGE =
            "Previous assignment ID must not be null.";

    // Risk inputs
    public static final String PROBABILITY_NOT_NULL_MESSAGE = "Probability must not be null.";
    public static final String IMPACT_LEVEL_NOT_NULL_MESSAGE = "Impact Level must not be null.";

    // Review input validation
    public static final String DECISION_NOT_BLANK_MESSAGE = "Decision must not be blank.";
    public static final String DECISION_NOT_NULL_MESSAGE = "Decision must not be null.";
    public static final String JUSTIFICATION_NOT_BLANK_MESSAGE = "Justification must not be blank.";
    public static final String JUSTIFICATION_NOT_NULL_MESSAGE = "Justification must not be null.";

    // Change and Action title
    public static final int TITLE_MAX_LENGTH = 200;
    public static final String TITLE_MAX_LENGTH_EXCEEDED_MESSAGE =
            "Title exceeds maximum length of " + TITLE_MAX_LENGTH + " characters.";
    public static final String TITLE_NOT_BLANK_MESSAGE = "Title must not be blank.";
    public static final String TITLE_NOT_NULL_MESSAGE = "Title must not be null.";
    /**
     * Excludes HTML delimiters, ampersands, and control characters.
     */
    public static final String TITLE_PATTERN =
            "^[^<>&\\p{Cntrl}]{1," + TITLE_MAX_LENGTH + "}$";
    public static final String TITLE_PATTERN_UNMATCHED_MESSAGE =
            "Title must be 1–" + TITLE_MAX_LENGTH
                    + " characters and must not contain HTML injection characters (< > &) or control characters.";

    // Optional/required long-form text
    public static final int DESCRIPTION_MAX_LENGTH = 4000;
    public static final String DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE =
            "Description exceeds maximum length of " + DESCRIPTION_MAX_LENGTH + " characters.";
    public static final String DESCRIPTION_NOT_BLANK_MESSAGE = "Description must not be blank.";
    public static final String DESCRIPTION_NOT_NULL_MESSAGE = "Description must not be null.";

    public static final int ROLLBACK_PLAN_MAX_LENGTH = 4000;
    public static final String ROLLBACK_PLAN_MAX_LENGTH_EXCEEDED_MESSAGE =
            "Rollback plan exceeds maximum length of " + ROLLBACK_PLAN_MAX_LENGTH + " characters.";
    public static final String ROLLBACK_PLAN_NOT_BLANK_MESSAGE = "Rollback plan must not be blank.";
    public static final String ROLLBACK_PLAN_NOT_NULL_MESSAGE = "Rollback plan must not be null.";

    // Attachment filename
    public static final int ATTACHMENT_NAME_MAX_LENGTH = 255;
    public static final String ATTACHMENT_NAME_MAX_LENGTH_EXCEEDED_MESSAGE =
            "Attachment name exceeds maximum length of " + ATTACHMENT_NAME_MAX_LENGTH + " characters.";
    public static final String ATTACHMENT_NAME_PATTERN =
            "^[\\p{L}\\p{N}][\\p{L}\\p{N} .\\-_]{0," + ATTACHMENT_NAME_MAX_LENGTH + "}$";
    public static final String ATTACHMENT_NAME_PATTERN_UNMATCHED_MESSAGE =
            "Attachment name must start with a letter or digit, be 1–" + ATTACHMENT_NAME_MAX_LENGTH
                    + " characters long, and contain only letters, digits, spaces, dots, hyphens, or underscores.";
    public static final String ATTACHMENT_NAME_NOT_NULL_MESSAGE = "Attachment name must not be null.";
    public static final String ATTACHMENT_NAME_NOT_BLANK_MESSAGE = "Attachment name must not be blank.";

    public static final int ATTACHMENT_EXTENSION_MAX_LENGTH = 10;
    public static final String ATTACHMENT_EXTENSION_MAX_LENGTH_EXCEEDED_MESSAGE =
            "Attachment extension exceeds maximum length of " + ATTACHMENT_EXTENSION_MAX_LENGTH + " characters.";
    public static final String ATTACHMENT_EXTENSION_PATTERN =
            "^[a-zA-Z0-9]{1," + ATTACHMENT_EXTENSION_MAX_LENGTH + "}$";
    public static final String ATTACHMENT_EXTENSION_PATTERN_UNMATCHED_MESSAGE =
            "Extension must be 1–" + ATTACHMENT_EXTENSION_MAX_LENGTH
                    + " alphanumeric characters with no dots, slashes, or spaces.";
    public static final String ATTACHMENT_EXTENSION_NOT_NULL_MESSAGE = "Attachment extension must not be null.";
    public static final String ATTACHMENT_EXTENSION_NOT_BLANK_MESSAGE = "Attachment extension must not be blank.";
}
