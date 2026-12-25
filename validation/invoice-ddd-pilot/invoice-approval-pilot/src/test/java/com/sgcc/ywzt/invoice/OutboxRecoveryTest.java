package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.infrastructure.mq.OutboxDispatchService;
import com.sgcc.ywzt.invoice.infrastructure.mq.OutboxMessage;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = PilotTestConfiguration.class)
public class OutboxRecoveryTest extends ApprovalTestSupport {
    @Autowired OutboxDispatchService dispatcher;

    @Test
    public void failedPublicationRemainsDueForRetryWithTheSameIdentity() {
        String eventId = approve(pending("A"), "one").getEventId();
        List<String> published = new ArrayList<>();
        publisher.action = (id, payload) -> {
            published.add(id);
            throw new IllegalStateException("simulated publisher failure");
        };

        assertTrue(dispatcher.dispatchOne());
        OutboxMessage failed = message(eventId);
        assertEquals(OutboxMessage.State.PENDING, failed.getDeliveryState());
        assertEquals(1, failed.getAttemptCount());
        assertEquals("java.lang.IllegalStateException", failed.getLastError());
        assertFalse(dispatcher.dispatchOne());

        clock.advance(10);
        publisher.action = (id, payload) -> published.add(id);
        assertTrue(dispatcher.dispatchOne());
        assertEquals(Arrays.asList(eventId, eventId), published);
        assertEquals(OutboxMessage.State.SENT, message(eventId).getDeliveryState());
        assertEquals(2, message(eventId).getAttemptCount());
        assertFalse(dispatcher.dispatchOne());
    }

    @Test
    public void acceptedPublicationWithFailedAcknowledgmentRecoversAfterLeaseExpiry() {
        String eventId = approve(pending("A"), "one").getEventId();
        List<String> published = new ArrayList<>();
        publisher.action = (id, payload) -> published.add(id);

        sql.execute("alter table invoice_outbox add constraint ct08_block_ack check (delivery_state <> 'SENT')");
        try {
            try {
                dispatcher.dispatchOne();
                fail("Expected acknowledgment write failure");
            } catch (DataIntegrityViolationException expected) {
                assertEquals(OutboxMessage.State.SENDING, message(eventId).getDeliveryState());
                assertFalse(dispatcher.dispatchOne());
            }
        } finally {
            sql.execute("alter table invoice_outbox drop constraint ct08_block_ack");
        }

        clock.advance(30);
        assertTrue(dispatcher.dispatchOne());
        assertEquals(Arrays.asList(eventId, eventId), published);
        assertEquals(OutboxMessage.State.SENT, message(eventId).getDeliveryState());
        assertEquals(2, message(eventId).getAttemptCount());
    }

    @Test
    public void expiredWorkerCannotReleaseTheNewWorkersActiveLease() {
        InvoiceRecord row = pending("A");
        String eventId = approve(row, "one").getEventId();
        List<String> published = new ArrayList<>();
        publisher.action = (id, payload) -> {
            published.add(id);
            clock.advance(30);
            publisher.action = (newId, newPayload) -> published.add(newId);
            sql.execute("alter table invoice_outbox add constraint ct08_hold_lease check (delivery_state <> 'SENT')");
            try {
                dispatcher.dispatchOne();
                fail("Expected the new worker to retain its lease after acknowledgment failure");
            } catch (DataIntegrityViolationException expected) {
                assertEquals(OutboxMessage.State.SENDING, message(eventId).getDeliveryState());
                assertEquals(2, message(eventId).getAttemptCount());
            } finally {
                sql.execute("alter table invoice_outbox drop constraint ct08_hold_lease");
            }
            throw new IllegalStateException("old worker completes late");
        };

        assertTrue(dispatcher.dispatchOne());
        assertEquals(Arrays.asList(eventId, eventId), published);
        assertEquals(OutboxMessage.State.SENDING, message(eventId).getDeliveryState());
        assertEquals(2, message(eventId).getAttemptCount());
        assertNull(message(eventId).getLastError());
        assertFalse(dispatcher.dispatchOne());
    }

    private OutboxMessage message(String eventId) {
        return outbox.findByEventId(eventId).get();
    }
}
