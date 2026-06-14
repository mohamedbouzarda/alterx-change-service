package org.dxc.changeservice.outbox.domain.constraints;

/**
 * Validation limits and messages for the outbox domain model.
 */
public final class DomainConstraints {
    private DomainConstraints() {
    }

    // AGGREGATE_ID
    /**
     * M a x  a g g r e g a t e  i d  l e n g t h constant.
     */
    public static final int MAX_AGGREGATE_ID_LENGTH = 40;
    /**
     * M a x  a g g r e g a t e  i d  l e n g t h  e x c e e d e d  m e s s a g e constant.
     */
    public static final String MAX_AGGREGATE_ID_LENGTH_EXCEEDED_MESSAGE = "Aggregate ID must be at most" + MAX_AGGREGATE_ID_LENGTH + "characters long";
    /**
     * A g g r e g a t e  i d  n o t  n u l l  m e s s a g e constant.
     */
    public static final String AGGREGATE_ID_NOT_NULL_MESSAGE = "Aggregate ID cannot be null";
    /**
     * A g g r e g a t e  i d  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String AGGREGATE_ID_NOT_BLANK_MESSAGE = "Aggregate ID cannot be blank";

    // EVENT_TYPE
    /**
     * M a x  e v e n t  t y p e  l e n g t h constant.
     */
    public static final int MAX_EVENT_TYPE_LENGTH = 100;
    /**
     * M a x  e v e n t  t y p e  l e n g t h  e x c e e d e d  m e s s a g e constant.
     */
    public static final String MAX_EVENT_TYPE_LENGTH_EXCEEDED_MESSAGE = "Event type must be at most" + MAX_EVENT_TYPE_LENGTH + "characters long";
    /**
     * E v e n t  t y p e  n o t  n u l l  m e s s a g e constant.
     */
    public static final String EVENT_TYPE_NOT_NULL_MESSAGE = "Event type cannot be null";
    /**
     * E v e n t  t y p e  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String EVENT_TYPE_NOT_BLANK_MESSAGE = "Event type cannot be blank";

    // PAYLOAD
    /**
     * M a x  p a y l o a d  l e n g t h constant.
     */
    public static final int MAX_PAYLOAD_LENGTH = 10000;
    /**
     * M a x  p a y l o a d  l e n g t h  e x c e e d e d  m e s s a g e constant.
     */
    public static final String MAX_PAYLOAD_LENGTH_EXCEEDED_MESSAGE = "Payload must be at most" + MAX_PAYLOAD_LENGTH + "characters long";
    /**
     * P a y l o a d  n o t  n u l l  m e s s a g e constant.
     */
    public static final String PAYLOAD_NOT_NULL_MESSAGE = "Payload cannot be null";
    /**
     * P a y l o a d  n o t  b l a n k  m e s s a g e constant.
     */
    public static final String PAYLOAD_NOT_BLANK_MESSAGE = "Payload cannot be blank";

    // OCCURRED_ON
    /**
     * O c c u r r e d  o n  n o t  n u l l  m e s s a g e constant.
     */
    public static final String OCCURRED_ON_NOT_NULL_MESSAGE = "Occurred on cannot be null";
}
