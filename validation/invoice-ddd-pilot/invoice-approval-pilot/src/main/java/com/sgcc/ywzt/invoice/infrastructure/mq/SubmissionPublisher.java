package com.sgcc.ywzt.invoice.infrastructure.mq;

@FunctionalInterface
public interface SubmissionPublisher {
    void publish(String eventId, String payload);
}
