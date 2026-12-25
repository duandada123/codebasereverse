package com.sgcc.ywzt.invoice.infrastructure.mq;

import com.sinogale.jpa.support.BaseJpaAggregate;
import lombok.Getter;

import java.time.Instant;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Index;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Getter
@Entity
@Table(name = "invoice_outbox", uniqueConstraints = {
    @UniqueConstraint(name = "uk_outbox_event", columnNames = "event_id"),
    @UniqueConstraint(name = "uk_outbox_round", columnNames = {"event_type", "invoice_record_id", "review_round"})
}, indexes = {
    @Index(name = "ix_outbox_due", columnList = "delivery_state,next_attempt_at"),
    @Index(name = "ix_outbox_lease", columnList = "delivery_state,lease_until")
})
public class OutboxMessage extends BaseJpaAggregate {
    public enum State { PENDING, SENDING, SENT }

    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;
    @Column(name = "event_type", nullable = false, length = 40)
    private String eventType;
    @Column(name = "invoice_record_id", nullable = false)
    private long invoiceRecordId;
    @Column(name = "review_round", nullable = false)
    private long reviewRound;
    @Column(name = "payload", nullable = false, length = 2048)
    private String payload;
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_state", nullable = false, length = 16)
    private State deliveryState;
    @Column(name = "attempt_count", nullable = false)
    private long attemptCount;
    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;
    @Column(name = "claim_token", length = 36)
    private String claimToken;
    @Column(name = "lease_until")
    private Instant leaseUntil;
    @Column(name = "last_error", length = 128)
    private String lastError;

    protected OutboxMessage() {
    }

    public OutboxMessage(String eventId, long invoiceRecordId, long reviewRound, String payload, Instant now) {
        this.eventId = eventId;
        this.eventType = "SUBMIT_APPROVED_INVOICE";
        this.invoiceRecordId = invoiceRecordId;
        this.reviewRound = reviewRound;
        this.payload = payload;
        this.deliveryState = State.PENDING;
        this.nextAttemptAt = now;
    }

    void claim(String token, Instant until) {
        deliveryState = State.SENDING;
        attemptCount++;
        claimToken = token;
        leaseUntil = until;
    }

    void finish(String token, Instant now, Instant retryAt, String error) {
        if (deliveryState != State.SENDING || !token.equals(claimToken) || !leaseUntil.isAfter(now)) {
            return;
        }
        deliveryState = error == null ? State.SENT : State.PENDING;
        nextAttemptAt = error == null ? null : retryAt;
        lastError = error;
        claimToken = null;
        leaseUntil = null;
    }
}
