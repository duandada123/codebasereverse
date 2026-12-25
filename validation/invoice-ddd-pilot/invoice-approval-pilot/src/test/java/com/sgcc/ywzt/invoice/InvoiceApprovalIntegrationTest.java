package com.sgcc.ywzt.invoice;

import com.fasterxml.jackson.databind.JsonNode;
import com.sgcc.ywzt.invoice.domain.invoicerecord.AuditStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceAuditRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceType;
import com.sgcc.ywzt.invoice.domain.invoicerecord.dto.InvoiceAuditPassDto;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceAuditVo;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceAuditErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.mq.OutboxMessage;
import com.sinogale.common.constants.ValidStatus;
import com.sinogale.common.exception.BusinessException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Locale;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = PilotTestConfiguration.class)
public class InvoiceApprovalIntegrationTest extends ApprovalTestSupport {
    @Test
    public void approvesOnlyTheSelectedInvoiceInItsBatch() throws Exception {
        InvoiceRecord selected = pending("A");
        InvoiceRecord neighbor = pending("B");

        InvoiceAuditVo result = approve(selected, "one");
        InvoiceAuditRecord decision = decisions.findById(result.getDecisionId()).get();
        OutboxMessage message = outbox.findByEventId(result.getEventId()).get();
        JsonNode payload = json.readTree(message.getPayload());

        assertEquals("REVIEW_PASS", result.getApprovalStatus());
        assertEquals("PENDING", result.getSubmissionStatusAtApproval());
        assertEquals(AuditStatus.REVIEW_PASS, load(selected).getAuditStatus());
        assertEquals(InvoiceStatus.WAITING, load(selected).getInvoiceStatus());
        assertEquals(ValidStatus.INVALID, load(selected).getValidStatus());
        assertEquals(AuditStatus.UNDER_REVIEW, load(neighbor).getAuditStatus());
        assertEquals(selected.getId().longValue(), decision.getInvoiceRecordId());
        assertEquals("reviewer-1", decision.getOperateUser());
        assertEquals("PASS", decision.getDecision());
        assertEquals(1, decision.getReviewRound());
        assertEquals(selected.getId().longValue(), payload.get("invoiceId").asLong());
        assertEquals("A", payload.get("applyFlowNo").asText());
        assertEquals(result.getEventId(), payload.get("eventId").asText());
        assertEquals(1, payload.get("schemaVersion").asInt());
        assertFalse(payload.has("applyBatchNo"));
        assertEquals(OutboxMessage.State.PENDING, message.getDeliveryState());
        assertCounts(1, 1);
    }

    @Test
    public void rollsBackRootAndDecisionWhenOutboxInsertFails() {
        InvoiceRecord row = pending("A");
        sql.execute("alter table invoice_outbox add constraint ct03_block_insert check (delivery_state <> 'PENDING')");
        try {
            BusinessException failure = assertFailure(InvoiceAuditErrorCode.PERSISTENCE_FAILED, () -> approve(row, "one"));
            StringBuilder causes = new StringBuilder();
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                causes.append(cause.getMessage()).append(' ');
            }
            assertTrue(causes.toString().toLowerCase(Locale.ROOT).contains("ct03_block_insert"));
            assertEquals(AuditStatus.UNDER_REVIEW, load(row).getAuditStatus());
            assertCounts(0, 0);
        } finally {
            sql.execute("alter table invoice_outbox drop constraint ct03_block_insert");
        }
        approve(row, "one");
        assertCounts(1, 1);
    }

    @Test
    public void replaysTheSavedResultAndRechecksAccess() {
        InvoiceRecord row = pending("A");
        InvoiceAuditVo first = approve(row, "same");
        InvoiceAuditVo repeat = approve(row, "same");
        assertEquals(first.getDecisionId(), repeat.getDecisionId());
        assertEquals(first.getEventId(), repeat.getEventId());
        assertCounts(1, 1);

        access.revoke(row.getId());
        assertFailure(InvoiceAuditErrorCode.FORBIDDEN, () -> approve(row, "same"));
        assertCounts(1, 1);
    }

    @Test
    public void rejectsSameKeyWithDifferentTargetOrRound() {
        InvoiceRecord first = pending("A");
        InvoiceRecord other = pending("B");
        approve(first, "same");
        assertFailure(InvoiceAuditErrorCode.IDEMPOTENCY_CONFLICT, () -> approve(other, "same"));
        assertFailure(InvoiceAuditErrorCode.IDEMPOTENCY_CONFLICT, () ->
                approvals.auditPass(new InvoiceAuditPassDto(first.getId(), 2, "same")));
        assertEquals(AuditStatus.UNDER_REVIEW, load(other).getAuditStatus());
        assertCounts(1, 1);
    }

    @Test
    public void rejectsUnsupportedTypeStateRoundAndUnauthorizedObject() {
        InvoiceRecord ordinary = seed("ordinary", InvoiceType.PLAIN_INVOICE, InvoiceStatus.WAITING,
                AuditStatus.UNDER_REVIEW);
        InvoiceRecord decided = seed("decided", InvoiceType.SPECIAL_INVOICE, InvoiceStatus.WAITING,
                AuditStatus.REVIEW_REJECT);
        InvoiceRecord completed = seed("complete", InvoiceType.SPECIAL_INVOICE, InvoiceStatus.COMPLETE,
                AuditStatus.UNDER_REVIEW);
        InvoiceRecord row = pending("A");
        assertFailure(InvoiceAuditErrorCode.UNSUPPORTED_TYPE, () -> approve(ordinary, "a"));
        assertFailure(InvoiceAuditErrorCode.STATE_CONFLICT, () -> approve(decided, "b"));
        assertFailure(InvoiceAuditErrorCode.STATE_CONFLICT, () -> approve(completed, "c"));
        assertFailure(InvoiceAuditErrorCode.ROUND_CONFLICT, () ->
                approvals.auditPass(new InvoiceAuditPassDto(row.getId(), 2, "d")));
        assertFailure(InvoiceAuditErrorCode.INVALID_INPUT, () -> approve(row, " "));
        access.revoke(row.getId());
        assertFailure(InvoiceAuditErrorCode.FORBIDDEN, () -> approve(row, "e"));
        access.clearIdentity();
        assertFailure(InvoiceAuditErrorCode.FORBIDDEN, () -> approve(row, "f"));
        assertEquals(AuditStatus.UNDER_REVIEW, load(row).getAuditStatus());
        assertCounts(0, 0);
    }
}
