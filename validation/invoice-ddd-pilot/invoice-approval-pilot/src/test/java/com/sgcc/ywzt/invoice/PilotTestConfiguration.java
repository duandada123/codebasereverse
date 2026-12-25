package com.sgcc.ywzt.invoice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceAuditErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.facade.ApprovalAccessPolicy;
import com.sgcc.ywzt.invoice.infrastructure.facade.InvoiceResultSourcePolicy;
import com.sgcc.ywzt.invoice.infrastructure.facade.ReopenContinuationAccessPolicy;
import com.sgcc.ywzt.invoice.infrastructure.mq.SubmissionPublisher;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;

@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan
public class PilotTestConfiguration {
    @Bean
    TestAccessPolicy accessPolicy() { return new TestAccessPolicy(); }

    @Bean
    TestPublisher publisher() { return new TestPublisher(); }

    @Bean
    TestClock clock() { return new TestClock(); }

    @Bean
    ObjectMapper objectMapper() { return new ObjectMapper(); }

    @Bean
    TestResultSourcePolicy resultSourcePolicy() { return new TestResultSourcePolicy(); }

    @Bean
    TestContinuationAccess continuationAccess() { return new TestContinuationAccess(); }

    @Bean
    RegistrationTestAdapters.Access registrationAccess() { return new RegistrationTestAdapters.Access(); }

    @Bean
    RegistrationTestAdapters.Rules registrationRules() { return new RegistrationTestAdapters.Rules(); }

    @Bean
    PreviewTestAccess previewAccess() { return new PreviewTestAccess(); }

    static final class TestContinuationAccess implements ReopenContinuationAccessPolicy {
        private final ThreadLocal<String> identity = new ThreadLocal<>();
        private final Set<String> requests = ConcurrentHashMap.newKeySet();

        void authenticate() { identity.set("reopen-worker"); }
        void clearIdentity() { identity.remove(); }
        void grant(String request) { requests.add(request); }
        void reset() {
            clearIdentity();
            requests.clear();
        }

        @Override
        public void requireAccess(String reopenRequestId) {
            if (!"reopen-worker".equals(identity.get()) || !requests.contains(reopenRequestId)) {
                throw InvoiceResultErrorCode.UNTRUSTED_SOURCE.failure();
            }
        }
    }

    @Bean
    ResultReadBarriers resultReadBarriers() { return new ResultReadBarriers(); }

    static final class TestResultSourcePolicy implements InvoiceResultSourcePolicy {
        private final ThreadLocal<String> source = new ThreadLocal<>();
        private final ConcurrentMap<String, Set<String>> allowedRequests = new ConcurrentHashMap<>();

        void authenticate(String scope) { source.set(scope); }
        void clearIdentity() { source.remove(); }
        void grant(String scope, String request) {
            allowedRequests.computeIfAbsent(scope, key -> ConcurrentHashMap.newKeySet()).add(request);
        }
        void reset() {
            clearIdentity();
            allowedRequests.clear();
        }

        @Override
        public String requireSourceScope(String request) {
            String scope = source.get();
            Set<String> allowed = scope == null ? null : allowedRequests.get(scope);
            if (allowed == null || !allowed.contains(request)) {
                throw InvoiceResultErrorCode.UNTRUSTED_SOURCE.failure();
            }
            return scope;
        }
    }

    @Aspect
    static class ResultReadBarriers {
        final ThreadLocal<Runnable> afterInvoice = new ThreadLocal<>();
        final ThreadLocal<Runnable> afterOrder = new ThreadLocal<>();
        final ThreadLocal<Runnable> afterFlow = new ThreadLocal<>();
        final ThreadLocal<Runnable> afterRegistration = new ThreadLocal<>();
        final ThreadLocal<Runnable> afterPreviewLock = new ThreadLocal<>();

        @Around("bean(invoiceRecordRepository) && execution(* findById(..))")
        public Object afterInvoiceRead(ProceedingJoinPoint invocation) throws Throwable {
            return afterLookup(invocation, afterInvoice);
        }

        @Around("bean(orderApplyRecordRepository) && execution(* findById(..))")
        public Object afterOrderRead(ProceedingJoinPoint invocation) throws Throwable {
            return afterLookup(invocation, afterOrder);
        }

        @Around("bean(invoiceRecordRepository) && execution(* findByApplyFlowNo(..))")
        public Object afterFlowRead(ProceedingJoinPoint invocation) throws Throwable {
            return afterLookup(invocation, afterFlow);
        }

        @Around("bean(orderApplyRecordRepository) && execution(* findByBizSystemCodeAndTradeTypeCodeAndTradeFlowNo(..))")
        public Object afterRegistrationRead(ProceedingJoinPoint invocation) throws Throwable {
            return afterLookup(invocation, afterRegistration);
        }

        @Around("bean(orderApplyRecordRepository) && execution(* findForPreview(..))")
        public Object afterPreviewLock(ProceedingJoinPoint invocation) throws Throwable {
            return afterLookup(invocation, afterPreviewLock);
        }

        private Object afterLookup(ProceedingJoinPoint invocation, ThreadLocal<Runnable> hook) throws Throwable {
            Object row = invocation.proceed();
            Runnable barrier = hook.get();
            hook.remove();
            if (barrier != null) {
                barrier.run();
            }
            return row;
        }
    }

    static final class TestAccessPolicy implements ApprovalAccessPolicy {
        private final ThreadLocal<String> actor = new ThreadLocal<>();
        private final Set<Long> allowed = ConcurrentHashMap.newKeySet();
        final ThreadLocal<Runnable> afterAuthorization = new ThreadLocal<>();

        void authenticate() { actor.set("reviewer-1"); }
        void clearIdentity() { actor.remove(); }
        void grant(long invoiceId) { allowed.add(invoiceId); }
        void revoke(long invoiceId) { allowed.remove(invoiceId); }
        void reset() {
            clearIdentity();
            allowed.clear();
            afterAuthorization.remove();
        }

        @Override
        public String currentActorId() { return actor.get(); }

        @Override
        public void requireAccess(String actorId, InvoiceRecord invoice) {
            if (!"reviewer-1".equals(actorId) || !allowed.contains(invoice.getId())) {
                throw InvoiceAuditErrorCode.FORBIDDEN.failure();
            }
            Runnable hook = afterAuthorization.get();
            afterAuthorization.remove();
            if (hook != null) {
                hook.run();
            }
        }
    }

    static final class TestPublisher implements SubmissionPublisher {
        BiConsumer<String, String> action = (id, payload) -> {};

        @Override
        public void publish(String eventId, String payload) {
            if (TransactionSynchronizationManager.isActualTransactionActive()) {
                throw new AssertionError("Publisher called inside a database transaction");
            }
            action.accept(eventId, payload);
        }
    }

    static final class TestClock extends Clock {
        private static final Instant START = Instant.parse("2026-11-06T00:00:00Z");
        private final AtomicReference<Instant> now = new AtomicReference<>(START);

        void reset() { now.set(START); }
        void advance(long seconds) { now.updateAndGet(value -> value.plusSeconds(seconds)); }

        @Override
        public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override
        public Clock withZone(ZoneId zone) { return Clock.fixed(now.get(), zone); }
        @Override
        public Instant instant() { return now.get(); }
    }
}
