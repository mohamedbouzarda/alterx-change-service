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

    /**
     * C h a n g e  i d  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String CHANGE_ID_NOT_BLANK_MESSAGE = "Change ID must not be blank.";

    /**
     * C h a n g e  i d  n o t  n u l l  m e s s a g e constant.
     */
    public static final String CHANGE_ID_NOT_NULL_MESSAGE = "Change ID must not be null.";

    // =========================================================================
    // Change — ChangeKey
    // =========================================================================

    /**
     * C h a n g e  k e y  p a t t e r n constant.
     */
    public static final String CHANGE_KEY_PATTERN = "^CHG-\\d{6}-\\d{4}$";

    /**
     * C h a n g e  k e y  p a t t e r n  u n m a t c h e d  m e s s a g e constant.
     */
    public static final String CHANGE_KEY_PATTERN_UNMATCHED_MESSAGE = "Invalid Change Key format. Expected CHG-YYYYMM-NNNN";

    /**
     * C h a n g e  k e y  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String CHANGE_KEY_NOT_BLANK_MESSAGE = "Change Key must not be blank.";

    /**
     * C h a n g e  k e y  n o t  n u l l  m e s s a g e constant.
     */
    public static final String CHANGE_KEY_NOT_NULL_MESSAGE = "Change Key must not be null.";

    // =========================================================================
    // Change — ChangeKey
    // =========================================================================

    /**
     * C h a n g e  l e a d  i d  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String CHANGE_LEAD_ID_NOT_BLANK_MESSAGE = "Change Lead ID must not be blank.";

    /**
     * C h a n g e  l e a d  i d  n o t  n u l l  m e s s a g e constant.
     */
    public static final String CHANGE_LEAD_ID_NOT_NULL_MESSAGE = "Change Lead ID must not be null.";

    // =========================================================================
    // Change — Probability
    // =========================================================================

    /**
     * P r o b a b i l i t y  n o t  n u l l  m e s s a g e constant.
     */
    public static final String PROBABILITY_NOT_NULL_MESSAGE = "Probability must not be null.";

    // =========================================================================
    // Change — ImpactLevel
    // =========================================================================

    /**
     * M p a c t  l e v e l  n o t  n u l l  m e s s a g e constant.
     */
    public static final String IMPACT_LEVEL_NOT_NULL_MESSAGE = "Impact Level must not be null.";

    // =========================================================================
    // REVIEW_ASSIGNMENT — TeamLeadId
    // =========================================================================
    /**
     * T e a m  l e a d  i d  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String TEAM_LEAD_ID_NOT_BLANK_MESSAGE = "Team Lead ID must not be blank.";

    /**
     * T e a m  l e a d  i d  n o t  n u l l  m e s s a g e constant.
     */
    public static final String TEAM_LEAD_ID_NOT_NULL_MESSAGE = "Team Lead ID must not be null.";

    // =========================================================================
    // REVIEW_ASSIGNMENT — Decision
    // =========================================================================
    /**
     * D e c i s i o n  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String DECISION_NOT_BLANK_MESSAGE = "Decision must not be blank.";

    /**
     * D e c i s i o n  n o t  n u l l  m e s s a g e constant.
     */
    public static final String DECISION_NOT_NULL_MESSAGE = "Decision must not be null.";

    // =========================================================================
    // REVIEW_ASSIGNMENT — Justification
    // =========================================================================
    /**
     * J u s t i f i c a t i o n  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String JUSTIFICATION_NOT_BLANK_MESSAGE = "Justification must not be blank.";

    /**
     * J u s t i f i c a t i o n  n o t  n u l l  m e s s a g e constant.
     */
    public static final String JUSTIFICATION_NOT_NULL_MESSAGE = "Justification must not be null.";

    // =========================================================================
    // Change — Title / Action — Title
    // =========================================================================

    /**
     * T i t l e  m a x  l e n g t h constant.
     */
    public static final int TITLE_MAX_LENGTH = 200;

    /**
     * T i t l e  m a x  l e n g t h  e x c e e d e d  m e s s a g e constant.
     */
    public static final String TITLE_MAX_LENGTH_EXCEEDED_MESSAGE = "Title exceeds maximum length of " + TITLE_MAX_LENGTH + " characters.";

    /**
     * T i t l e  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String TITLE_NOT_BLANK_MESSAGE = "Title must not be blank.";

    /**
     * T i t l e  n o t  n u l l  m e s s a g e constant.
     */
    public static final String TITLE_NOT_NULL_MESSAGE = "Title must not be null.";

    /**
     * T i t l e  p a t t e r n constant.
     */
    public static final String TITLE_PATTERN = "^[^<>&\\p{Cntrl}]{1," + TITLE_MAX_LENGTH + "}$";

    /**
     * T i t l e  p a t t e r n  u n m a t c h e d  m e s s a g e constant.
     */
    public static final String TITLE_PATTERN_UNMATCHED_MESSAGE =
            "Title must be 1–" + TITLE_MAX_LENGTH + " characters and must not contain HTML injection characters (< > &) or control characters.";

    // =========================================================================
    // Change — Description / Action — Description
    // =========================================================================

    /**
     * D e s c r i p t i o n  m a x  l e n g t h constant.
     */
    public static final int DESCRIPTION_MAX_LENGTH = 4000;

    /**
     * D e s c r i p t i o n  m a x  l e n g t h  e x c e e d e d  m e s s a g e constant.
     */
    public static final String DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE = "Description exceeds maximum length of " + DESCRIPTION_MAX_LENGTH + " characters.";

    /**
     * D e s c r i p t i o n  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String DESCRIPTION_NOT_BLANK_MESSAGE = "Description must not be blank.";

    /**
     * D e s c r i p t i o n  n o t  n u l l  m e s s a g e constant.
     */
    public static final String DESCRIPTION_NOT_NULL_MESSAGE = "Description must not be null.";

    // =========================================================================
    // Action — RollbackPlan
    // =========================================================================

    /**
     * R o l l b a c k  p l a n  m a x  l e n g t h constant.
     */
    public static final int ROLLBACK_PLAN_MAX_LENGTH = 4000;

    /**
     * R o l l b a c k  p l a n  m a x  l e n g t h  e x c e e d e d  m e s s a g e constant.
     */
    public static final String ROLLBACK_PLAN_MAX_LENGTH_EXCEEDED_MESSAGE = "Rollback plan exceeds maximum length of " + ROLLBACK_PLAN_MAX_LENGTH + " characters.";

    /**
     * R o l l b a c k  p l a n  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String ROLLBACK_PLAN_NOT_BLANK_MESSAGE = "Rollback plan must not be blank.";

    /**
     * R o l l b a c k  p l a n  n o t  n u l l  m e s s a g e constant.
     */
    public static final String ROLLBACK_PLAN_NOT_NULL_MESSAGE = "Rollback plan must not be null.";

    // =========================================================================
    // Attachment — Name
    // =========================================================================

    /**
     * A t t a c h m e n t  n a m e  m a x  l e n g t h constant.
     */
    public static final int ATTACHMENT_NAME_MAX_LENGTH = 255;

    /**
     * A t t a c h m e n t  n a m e  m a x  l e n g t h  e x c e e d e d  m e s s a g e constant.
     */
    public static final String ATTACHMENT_NAME_MAX_LENGTH_EXCEEDED_MESSAGE = "Attachment name exceeds maximum length of " + ATTACHMENT_NAME_MAX_LENGTH + " characters.";

    /**
     * A t t a c h m e n t  n a m e  p a t t e r n constant.
     */
    public static final String ATTACHMENT_NAME_PATTERN =
            "^[\\p{L}\\p{N}][\\p{L}\\p{N} .\\-_]{0," + ATTACHMENT_NAME_MAX_LENGTH + "}$";

    /**
     * A t t a c h m e n t  n a m e  p a t t e r n  u n m a t c h e d  m e s s a g e constant.
     */
    public static final String ATTACHMENT_NAME_PATTERN_UNMATCHED_MESSAGE =
            "Attachment name must start with a letter or digit, be 1–" + ATTACHMENT_NAME_MAX_LENGTH + " characters long, "
                    + "and contain only letters, digits, spaces, dots, hyphens, or underscores.";

    /**
     * A t t a c h m e n t  n a m e  n o t  n u l l  m e s s a g e constant.
     */
    public static final String ATTACHMENT_NAME_NOT_NULL_MESSAGE = "Attachment name must not be null.";

    /**
     * A t t a c h m e n t  n a m e  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String ATTACHMENT_NAME_NOT_BLANK_MESSAGE = "Attachment name must not be blank.";

    // =========================================================================
    // Attachment — Extension
    // =========================================================================

    /**
     * A t t a c h m e n t  e x t e n s i o n  m a x  l e n g t h constant.
     */
    public static final int ATTACHMENT_EXTENSION_MAX_LENGTH = 10;

    /**
     * A t t a c h m e n t  e x t e n s i o n  m a x  l e n g t h  e x c e e d e d  m e s s a g e constant.
     */
    public static final String ATTACHMENT_EXTENSION_MAX_LENGTH_EXCEEDED_MESSAGE = "Attachment extension exceeds maximum length of " + ATTACHMENT_EXTENSION_MAX_LENGTH + " characters.";

    /**
     * A t t a c h m e n t  e x t e n s i o n  p a t t e r n constant.
     */
    public static final String ATTACHMENT_EXTENSION_PATTERN = "^[a-zA-Z0-9]{1," + ATTACHMENT_EXTENSION_MAX_LENGTH + "}$";

    /**
     * A t t a c h m e n t  e x t e n s i o n  p a t t e r n  u n m a t c h e d  m e s s a g e constant.
     */
    public static final String ATTACHMENT_EXTENSION_PATTERN_UNMATCHED_MESSAGE =
            "Extension must be 1–" + ATTACHMENT_EXTENSION_MAX_LENGTH + " alphanumeric characters with no dots, slashes, or spaces.";

    /**
     * A t t a c h m e n t  e x t e n s i o n  n o t  n u l l  m e s s a g e constant.
     */
    public static final String ATTACHMENT_EXTENSION_NOT_NULL_MESSAGE = "Attachment extension must not be null.";

    /**
     * A t t a c h m e n t  e x t e n s i o n  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String ATTACHMENT_EXTENSION_NOT_BLANK_MESSAGE = "Attachment extension must not be blank.";

}
