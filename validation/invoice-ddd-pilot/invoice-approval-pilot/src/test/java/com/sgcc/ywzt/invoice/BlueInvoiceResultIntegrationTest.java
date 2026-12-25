package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.applyrecord.MakeOutStatus;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.AuditStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceChangeRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceType;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.BlueInvoiceResultVo.Reason;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.BlueInvoiceResultVo.Status;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.BlueInvoiceResultVo;
import com.sgcc.ywzt.invoice.domain.request.InvoiceResultBinding;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import com.sinogale.common.exception.BusinessException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Locale;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = PilotTestConfiguration.class)
public class BlueInvoiceResultIntegrationTest extends BlueResultTestSupport {
    @Test
    public void completesApprovedApplicationAndRegistrationWithOneBlueFact() {
        InvoiceRecord invoice = pending("A");
        approve(invoice, "approve-A");
        OrderApplyRecord order = activeOrder(invoice);
        InvoiceResultBinding binding = bind("REQ-1", invoice, order, GENERATION, true);

        BlueInvoiceResultVo outcome = results.handleInvoiceResult(result("REQ-1", "000Ticket"));
        InvoiceChangeRecord fact = facts.findById(outcome.getFactId()).get();

        assertEquals(Status.ACCEPTED, outcome.getStatus());
        assertEquals(invoice.getId(), outcome.getInvoiceRecordId());
        assertEquals(InvoiceStatus.COMPLETE, load(invoice).getInvoiceStatus());
        assertEquals(AuditStatus.REVIEW_PASS, load(invoice).getAuditStatus());
        assertEquals(MakeOutStatus.HAS_MAKE_OUT, loadOrder(order).getMakeOutStatus());
        assertEquals(binding.getId(), fact.getBindingId());
        assertEquals(GENERATION, fact.getProcessingGeneration());
        assertEquals(1, load(invoice).getReviewRound());
        assertEquals(0, fact.getInvoiceKind());
        assertEquals("000100", fact.getDetails().getInvoiceNo());
        assertEquals("0098", fact.getDetails().getInvoiceCode());
        assertEquals("000Ticket", fact.getChannelInvoiceId());
        assertEquals(1, facts.count());
        assertCounts(1, 1);
    }

    @Test
    public void equivalentDeliveryReplaysWithoutChangingRootVersions() {
        InvoiceRecord invoice = approved("A");
        OrderApplyRecord order = activeOrder(invoice);
        bind("REQ-1", invoice, order, GENERATION, true);
        BlueInvoiceResultVo first = results.handleInvoiceResult(result("REQ-1", "T-1"));
        Integer invoiceVersion = load(invoice).getVersion();
        Integer orderVersion = loadOrder(order).getVersion();

        assertEquals(first.getFactId(), results.handleInvoiceResult(result("REQ-1", "T-1")).getFactId());
        BlueInvoiceResultVo repeat = results.handleInvoiceResult(result("REQ-1", "T-1", "000100",
                "60.00", "3.4000", "delivery-2"));

        assertEquals(Status.ALREADY_ACCEPTED, repeat.getStatus());
        assertEquals(first.getFactId(), repeat.getFactId());
        assertEquals(invoiceVersion, load(invoice).getVersion());
        assertEquals(orderVersion, loadOrder(order).getVersion());
        assertEquals(1, facts.count());
    }

    @Test
    public void conflictingResultsPreserveTheOriginalFact() {
        InvoiceRecord invoice = approved("A");
        InvoiceRecord other = approved("B");
        OrderApplyRecord otherOrder = activeOrder(other);
        bind("REQ-1", invoice, activeOrder(invoice), GENERATION, true);
        bind("REQ-2", other, otherOrder, GENERATION, true);
        Long factId = results.handleInvoiceResult(result("REQ-1", "T-1")).getFactId();

        assertReview(Reason.TICKET_BOUND_ELSEWHERE, result("REQ-2", "T-1"));
        assertReview(Reason.REQUEST_HAS_ANOTHER_TICKET, result("REQ-1", "T-2"));
        assertReview(Reason.FACT_CONTENT_CONFLICT,
                result("REQ-1", "T-1", "100", "60", "3.4", "delivery-3"));
        assertReview(Reason.FACT_CONTENT_CONFLICT,
                result("REQ-1", "T-1", "000100", "61", "3.4", "delivery-4"));
        assertEquals("000100", facts.findById(factId).get().getDetails().getInvoiceNo());
        assertEquals(InvoiceStatus.WAITING, load(other).getInvoiceStatus());
        assertEquals(MakeOutStatus.MAKING, loadOrder(otherOrder).getMakeOutStatus());
        assertEquals(1, facts.count());
    }

    @Test
    public void sameChannelInvoiceIdCanBelongToSeparateTrustedSourceScopes() {
        InvoiceRecord first = approved("A");
        InvoiceRecord other = approved("B");
        String otherScope = "test-channel:issuer-2";
        bind("REQ-1", first, activeOrder(first), GENERATION, true);
        bind(otherScope, "REQ-1", other, activeOrder(other), GENERATION, true);

        Long firstFact = results.handleInvoiceResult(result("REQ-1", "T-1")).getFactId();
        resultSource.authenticate(otherScope);
        BlueInvoiceResultVo outcome = results.handleInvoiceResult(result("REQ-1", "T-1"));

        assertEquals(Status.ACCEPTED, outcome.getStatus());
        assertEquals(other.getId(), outcome.getInvoiceRecordId());
        assertNotEquals(firstFact, outcome.getFactId());
        assertEquals(2, facts.count());
    }

    @Test
    public void firstArrivalForOldGenerationOrOwnerLeavesTheCurrentOrderIntact() {
        InvoiceRecord old = approved("A");
        InvoiceRecord current = approved("B");
        OrderApplyRecord active = activeOrder(current);
        bind("OLD-OWNER", old, active, GENERATION, true);
        bind("OLD-GENERATION", current, active, GENERATION - 1, true);

        assertReview(Reason.STALE_OWNERSHIP, result("OLD-OWNER", "T-1"));
        assertReview(Reason.STALE_OWNERSHIP, result("OLD-GENERATION", "T-2"));
        assertEquals(current.getId(), loadOrder(active).getActiveInvoiceId());
        assertEquals(GENERATION, loadOrder(active).getProcessingGeneration());
        assertEquals(active.getVersion(), loadOrder(active).getVersion());
        assertEquals(InvoiceStatus.WAITING, load(old).getInvoiceStatus());
        assertEquals(0, facts.count());
    }

    @Test
    public void alreadyAcceptedHistoryReplaysAfterOwnershipChanges() {
        InvoiceRecord old = approved("A");
        InvoiceRecord current = approved("B");
        OrderApplyRecord order = activeOrder(old);
        bind("REQ-1", old, order, GENERATION, true);
        Long factId = results.handleInvoiceResult(result("REQ-1", "T-1")).getFactId();

        sql.update("update order_apply_record set active_invoice_id=?, processing_generation=?, "
                + "make_out_status=2, version=version+1 where id=?", current.getId(), GENERATION + 1, order.getId());
        OrderApplyRecord before = loadOrder(order);
        BlueInvoiceResultVo replay = results.handleInvoiceResult(result("REQ-1", "T-1"));

        assertEquals(Status.ALREADY_ACCEPTED, replay.getStatus());
        assertEquals(factId, replay.getFactId());
        assertEquals(before.getVersion(), loadOrder(order).getVersion());
        assertEquals(current.getId(), loadOrder(order).getActiveInvoiceId());
        assertEquals(GENERATION + 1, loadOrder(order).getProcessingGeneration());
        assertEquals(MakeOutStatus.MAKING, loadOrder(order).getMakeOutStatus());
        assertEquals(InvoiceStatus.WAITING, load(current).getInvoiceStatus());
    }

    @Test
    public void refusesUntrustedOrUnboundResultsAndInvalidFirstArrivalState() {
        InvoiceRecord waitingForReview = pending("A");
        InvoiceRecord completed = seed("B", InvoiceType.SPECIAL_INVOICE, InvoiceStatus.COMPLETE,
                AuditStatus.REVIEW_PASS);
        InvoiceRecord partial = approved("C");
        bind("UNREVIEWED", waitingForReview, activeOrder(waitingForReview), GENERATION, true);
        bind("COMPLETE", completed, activeOrder(completed), GENERATION, true);
        bind("PARTIAL", partial, activeOrder(partial), GENERATION, false);
        resultSource.grant(SCOPE, "MISSING");

        assertResultError(InvoiceResultErrorCode.UNTRUSTED_SOURCE, () -> results.handleInvoiceResult(result("NOT-ALLOWED", "T")));
        assertReview(Reason.UNKNOWN_REQUEST, result("MISSING", "T"));
        assertReview(Reason.INVALID_INVOICE_STATE, result("UNREVIEWED", "T"));
        assertReview(Reason.INVALID_INVOICE_STATE, result("COMPLETE", "T"));
        assertReview(Reason.INCOMPLETE_COVERAGE, result("PARTIAL", "T"));
        resultSource.clearIdentity();
        assertResultError(InvoiceResultErrorCode.UNTRUSTED_SOURCE, () -> results.handleInvoiceResult(result("UNREVIEWED", "T")));
        assertEquals(InvoiceStatus.WAITING, load(partial).getInvoiceStatus());
        assertEquals(0, facts.count());
    }

    @Test
    public void factInsertFailureRollsBackBothFlushedRoots() {
        InvoiceRecord invoice = approved("A");
        OrderApplyRecord order = activeOrder(invoice);
        bind("REQ-1", invoice, order, GENERATION, true);
        sql.execute("alter table invoice_change_record add constraint bt06_block_fact check (invoice_kind <> 0)");
        try {
            BusinessException failure = assertResultError(InvoiceResultErrorCode.PERSISTENCE_FAILED,
                    () -> results.handleInvoiceResult(result("REQ-1", "T-1")));
            StringBuilder causes = new StringBuilder();
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                causes.append(cause.getMessage()).append(' ');
            }
            assertTrue(causes.toString().toLowerCase(Locale.ROOT).contains("bt06_block_fact"));
            assertEquals(InvoiceStatus.WAITING, load(invoice).getInvoiceStatus());
            assertEquals(MakeOutStatus.MAKING, loadOrder(order).getMakeOutStatus());
            assertEquals(invoice.getVersion(), load(invoice).getVersion());
            assertEquals(order.getVersion(), loadOrder(order).getVersion());
            assertEquals(0, facts.count());
        } finally {
            sql.execute("alter table invoice_change_record drop constraint bt06_block_fact");
        }
        assertEquals(Status.ACCEPTED, results.handleInvoiceResult(result("REQ-1", "T-1")).getStatus());
        assertEquals(1, facts.count());
    }
}
