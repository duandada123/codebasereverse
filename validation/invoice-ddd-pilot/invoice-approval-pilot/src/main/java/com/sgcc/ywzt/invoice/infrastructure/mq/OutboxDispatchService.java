package com.sgcc.ywzt.invoice.infrastructure.mq;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OutboxDispatchService {
    private final OutboxRepository repository;
    private final SubmissionPublisher publisher;
    private final TransactionTemplate transaction;
    private final Clock clock;
    private final long leaseSeconds;
    private final long retrySeconds;

    public OutboxDispatchService(OutboxRepository repository, SubmissionPublisher publisher,
                                 PlatformTransactionManager manager, Clock clock,
                                 @Value("${invoice.pilot.outbox.lease-seconds}") long leaseSeconds,
                                 @Value("${invoice.pilot.outbox.retry-seconds}") long retrySeconds) {
        if (leaseSeconds <= 0 || retrySeconds <= 0) {
            throw new IllegalArgumentException("Outbox lease and retry durations must be positive");
        }
        this.repository = repository;
        this.publisher = publisher;
        this.transaction = new TransactionTemplate(manager);
        this.clock = clock;
        this.leaseSeconds = leaseSeconds;
        this.retrySeconds = retrySeconds;
    }

    @Transactional(propagation = Propagation.NEVER)
    public boolean dispatchOne() {
        Claim claim;
        try {
            claim = transaction.execute(status -> claimDue());
        } catch (OptimisticLockingFailureException raced) {
            return false;
        }
        if (claim == null) {
            return false;
        }

        String error = null;
        try {
            publisher.publish(claim.eventId, claim.payload);
        } catch (RuntimeException failure) {
            // Keep the exception type as a recovery clue without storing external payloads or secrets.
            String type = failure.getClass().getName();
            error = type.substring(0, Math.min(type.length(), 128));
        }

        String publishError = error;
        try {
            transaction.execute(status -> {
                Instant now = clock.instant();
                repository.findById(claim.id).ifPresent(message ->
                        message.finish(claim.token, now, now.plusSeconds(retrySeconds), publishError));
                return null;
            });
        } catch (OptimisticLockingFailureException raced) {
            // Another worker replaced the lease while this worker was acknowledging.
        }
        return true;
    }

    private Claim claimDue() {
        Instant now = clock.instant();
        List<OutboxMessage> due = repository.findDue(OutboxMessage.State.PENDING,
                OutboxMessage.State.SENDING, now, PageRequest.of(0, 1));
        if (due.isEmpty()) {
            return null;
        }
        OutboxMessage message = due.get(0);
        String token = UUID.randomUUID().toString();
        message.claim(token, now.plusSeconds(leaseSeconds));
        repository.flush();
        return new Claim(message.getId(), token, message.getEventId(), message.getPayload());
    }

    @RequiredArgsConstructor
    private static final class Claim {
        private final long id;
        private final String token;
        private final String eventId;
        private final String payload;
    }
}
