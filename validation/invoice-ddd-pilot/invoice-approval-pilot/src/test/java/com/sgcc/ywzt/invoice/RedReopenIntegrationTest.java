package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.applyrecord.MakeOutStatus;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.AuditStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceChangeRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceReopenRecord.Stage;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceReopenRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.dto.RedInvoiceResultDto;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.BlueInvoiceResultVo;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceReopenVo.Reason;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceReopenVo.Status;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceReopenVo;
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
public class RedReopenIntegrationTest extends RedReopenTestSupport {
    @Test
    public void commitsRedFactAndPendingStageBeforeCreatingAFollowUp() {
        ReopenFixture fixture = preparingRed("A");

        InvoiceReopenVo confirmed = reopen.confirmRed(red(fixture));
        InvoiceChangeRecord fact = facts.findById(confirmed.getRedFactId()).get();

        assertEquals(Status.RED_CONFIRMED, confirmed.getStatus());
        assertEquals(Stage.RED_CONFIRMED_PENDING, confirmed.getStage());
        assertEquals(InvoiceStatus.DISCARD, load(fixture.original).getInvoiceStatus());
        assertEquals(fixture.blue.getId(), fact.getOriginalBlueFactId());
        assertEquals(fixture.request.getId(), fact.getReopenRecordId());
        assertEquals(InvoiceChangeRecord.RED_TICKET, fact.getInvoiceKind());
        assertNull(fact.getBindingId());
        assertEquals(confirmed.getRedFactId(), loadRequest(fixture).getRedFactId());
        assertNull(confirmed.getFollowUpInvoiceId());
        assertEquals(1, invoices.count());
        assertOriginalRegistration(fixture);
    }

    @Test
    public void rejectsChangedFactsAndReuseAcrossReopenRequests() {
        ReopenFixture fixture = preparingRed("A");
        RedInvoiceResultDto first = red(fixture);
        InvoiceReopenVo accepted = reopen.confirmRed(first);
        Integer originalVersion = load(fixture.original).getVersion();

        InvoiceReopenVo repeat = reopen.confirmRed(red(first.getChannelRequestRef(), first.getChannelInvoiceId(),
                first.getOriginalChannelInvoiceId(), "-60.00"));
        assertEquals(Status.ALREADY_CONFIRMED, repeat.getStatus());
        assertEquals(accepted.getRedFactId(), repeat.getRedFactId());
        assertRedReview(Reason.FACT_CONFLICT, red(first.getChannelRequestRef(), first.getChannelInvoiceId(),
                first.getOriginalChannelInvoiceId(), "-61"));
        assertRedReview(Reason.FACT_CONFLICT, red(first.getChannelRequestRef(), "ANOTHER-RED",
                first.getOriginalChannelInvoiceId(), "-60"));

        registeredRequest("SECOND", "SECOND-RED", fixture.blue, fixture.order.getId(), "FOLLOW-SECOND");
        assertRedReview(Reason.FACT_CONFLICT, red("SECOND-RED", first.getChannelInvoiceId(),
                first.getOriginalChannelInvoiceId(), "-60"));
        assertRedReview(Reason.FACT_CONFLICT, red("SECOND-RED", "ANOTHER-RED",
                first.getOriginalChannelInvoiceId(), "-60"));
        assertEquals(originalVersion, load(fixture.original).getVersion());
        assertEquals(2, facts.count());
    }

    @Test
    public void guardsRequestAuthorizationOriginalBindingAndPrestate() {
        ReopenFixture fixture = preparingRed("A");
        resultSource.grant(SCOPE, "UNKNOWN");
        assertRedReview(Reason.UNKNOWN_REQUEST, red("UNKNOWN", "T", fixture.blue.getChannelInvoiceId(), "-60"));
        assertRedReview(Reason.ORIGINAL_MISMATCH, red(fixture.request.getChannelRequestRef(), "T", "BAD", "-60"));
        registeredRequest("BAD-BIND", "BAD-REF", fixture.blue, fixture.order.getId() + 99, "FOLLOW-BAD");
        assertRedReview(Reason.ORIGINAL_MISMATCH, red("BAD-REF", "T", fixture.blue.getChannelInvoiceId(), "-60"));
        assertEquals(Reason.RED_NOT_CONFIRMED, reopen.resumeFollowUp(fixture.request.getReopenRequestId()).getReason());

        continuation.clearIdentity();
        assertResultError(InvoiceResultErrorCode.UNTRUSTED_SOURCE,
                () -> reopen.resumeFollowUp(fixture.request.getReopenRequestId()));
        resultSource.clearIdentity();
        assertResultError(InvoiceResultErrorCode.UNTRUSTED_SOURCE, () -> reopen.confirmRed(red(fixture)));
        resultSource.authenticate(SCOPE);

        sql.update("update invoice_record set invoice_status=2, version=version+1 where id=?", fixture.original.getId());
        assertRedReview(Reason.INVALID_ORIGINAL_STATE, red(fixture));
        assertEquals(Stage.WAITING_RED, loadRequest(fixture).getProcessState());
        assertEquals(1, facts.count());
        assertOriginalRegistration(fixture);
    }

    @Test
    public void finalRedStageWriteFailureRollsBackOriginalAndFact() {
        ReopenFixture fixture = preparingRed("A");
        sql.execute("alter table invoice_reopen_record add constraint rt04_block_pending "
                + "check (process_state <> 'RED_CONFIRMED_PENDING')");
        try {
            BusinessException failure = assertResultError(InvoiceResultErrorCode.PERSISTENCE_FAILED,
                    () -> reopen.confirmRed(red(fixture)));
            assertCause(failure, "rt04_block_pending");
            assertEquals(InvoiceStatus.MAKING_RED, load(fixture.original).getInvoiceStatus());
            assertEquals(fixture.original.getVersion(), load(fixture.original).getVersion());
            assertEquals(Stage.WAITING_RED, loadRequest(fixture).getProcessState());
            assertEquals(1, facts.count());
        } finally {
            sql.execute("alter table invoice_reopen_record drop constraint rt04_block_pending");
        }
        assertEquals(Status.RED_CONFIRMED, reopen.confirmRed(red(fixture)).getStatus());
    }

    @Test
    public void resumesExactlyOnePendingReviewApplicationAndTransfersRegistration() {
        ReopenFixture fixture = preparingRed("A");
        reopen.confirmRed(red(fixture));
        String id = fixture.request.getReopenRequestId();

        InvoiceReopenVo created = reopen.resumeFollowUp(id);
        InvoiceRecord followUp = invoices.findById(created.getFollowUpInvoiceId()).get();
        InvoiceReopenVo repeat = reopen.resumeFollowUp(id);

        assertEquals(Status.FOLLOW_UP_CREATED, created.getStatus());
        assertEquals(fixture.original.getId(), followUp.getOriginInvoiceRecordId());
        assertEquals(fixture.request.getId(), followUp.getReopenRecordId());
        assertEquals(InvoiceStatus.WAITING, followUp.getInvoiceStatus());
        assertEquals(AuditStatus.UNDER_REVIEW, followUp.getAuditStatus());
        assertEquals(1, followUp.getReviewRound());
        assertEquals(Status.ALREADY_CREATED, repeat.getStatus());
        assertEquals(created.getFollowUpInvoiceId(), repeat.getFollowUpInvoiceId());
        assertEquals(followUp.getId(), loadOrder(fixture.order).getActiveInvoiceId());
        assertEquals(GENERATION + 1, loadOrder(fixture.order).getProcessingGeneration());
        assertEquals(MakeOutStatus.REMAKING, loadOrder(fixture.order).getMakeOutStatus());
        assertEquals(2, invoices.count());
        assertCounts(0, 0);
    }

    @Test
    public void failedFollowUpCommitLeavesRedConfirmationRecoverable() {
        ReopenFixture fixture = preparingRed("A");
        InvoiceReopenVo confirmed = reopen.confirmRed(red(fixture));
        String id = fixture.request.getReopenRequestId();
        sql.execute("alter table invoice_reopen_record add constraint rt06_block_created "
                + "check (process_state <> 'FOLLOW_UP_CREATED')");
        try {
            BusinessException failure = assertResultError(InvoiceResultErrorCode.PERSISTENCE_FAILED,
                    () -> reopen.resumeFollowUp(id));
            assertCause(failure, "rt06_block_created");
            assertEquals(1, invoices.count());
            assertOriginalRegistration(fixture);
            assertEquals(InvoiceStatus.DISCARD, load(fixture.original).getInvoiceStatus());
            assertEquals(Stage.RED_CONFIRMED_PENDING, loadRequest(fixture).getProcessState());
            assertEquals(confirmed.getRedFactId(), loadRequest(fixture).getRedFactId());
            assertEquals(2, facts.count());
        } finally {
            sql.execute("alter table invoice_reopen_record drop constraint rt06_block_created");
        }
        assertEquals(Status.FOLLOW_UP_CREATED, reopen.resumeFollowUp(id).getStatus());
        assertEquals(Status.ALREADY_CREATED, reopen.resumeFollowUp(id).getStatus());
        assertEquals(2, invoices.count());
    }

    @Test
    public void lateRedReplayLeavesTheNewGenerationAndItsVersionsIntact() {
        ReopenFixture fixture = preparingRed("A");
        reopen.confirmRed(red(fixture));
        InvoiceReopenVo created = reopen.resumeFollowUp(fixture.request.getReopenRequestId());
        InvoiceRecord followUp = invoices.findById(created.getFollowUpInvoiceId()).get();
        OrderApplyRecord before = loadOrder(fixture.order);
        InvoiceReopenRecord beforeRequest = loadRequest(fixture);

        InvoiceReopenVo repeat = reopen.confirmRed(red(fixture));

        assertEquals(Status.ALREADY_CONFIRMED, repeat.getStatus());
        assertEquals(Stage.FOLLOW_UP_CREATED, repeat.getStage());
        assertEquals(created.getRedFactId(), repeat.getRedFactId());
        assertEquals(created.getFollowUpInvoiceId(), repeat.getFollowUpInvoiceId());
        assertEquals(before.getVersion(), loadOrder(fixture.order).getVersion());
        assertEquals(before.getActiveInvoiceId(), loadOrder(fixture.order).getActiveInvoiceId());
        assertEquals(before.getProcessingGeneration(), loadOrder(fixture.order).getProcessingGeneration());
        assertEquals(followUp.getVersion(), load(followUp).getVersion());
        assertEquals(beforeRequest.getVersion(), loadRequest(fixture).getVersion());
        assertEquals(2, invoices.count());
        assertEquals(2, facts.count());
    }

    @Test
    public void staleOwnershipBlocksTransferAndKeepsTheConfirmedRedFact() {
        ReopenFixture fixture = preparingRed("A");
        InvoiceReopenVo confirmed = reopen.confirmRed(red(fixture));
        InvoiceRecord other = approved("OTHER");
        sql.update("update order_apply_record set active_invoice_id=?, processing_generation=?, "
                + "make_out_status=2, version=version+1 where id=?", other.getId(),
                GENERATION + 1, fixture.order.getId());

        InvoiceReopenVo result = reopen.resumeFollowUp(fixture.request.getReopenRequestId());

        assertEquals(Status.REVIEW_REQUIRED, result.getStatus());
        assertEquals(Reason.STALE_OWNERSHIP, result.getReason());
        assertEquals(other.getId(), loadOrder(fixture.order).getActiveInvoiceId());
        assertEquals(GENERATION + 1, loadOrder(fixture.order).getProcessingGeneration());
        assertEquals(Stage.RED_CONFIRMED_PENDING, loadRequest(fixture).getProcessState());
        assertEquals(confirmed.getRedFactId(), loadRequest(fixture).getRedFactId());
        assertEquals(2, invoices.count());
    }

    @Test
    public void followUpBlueCompletesOnlyTheCurrentReopenGeneration() {
        ReopenFixture fixture = preparingRed("A");
        reopen.confirmRed(red(fixture));
        InvoiceReopenVo created = reopen.resumeFollowUp(fixture.request.getReopenRequestId());
        InvoiceRecord followUp = invoices.findById(created.getFollowUpInvoiceId()).get();
        access.grant(followUp.getId());
        approve(followUp, "approve-follow");
        OrderApplyRecord order = loadOrder(fixture.order);
        bind("FOLLOW-OLD", followUp, order, GENERATION, true);
        bind("FOLLOW-CURRENT", followUp, order, GENERATION + 1, true);

        assertReview(BlueInvoiceResultVo.Reason.STALE_OWNERSHIP, result("FOLLOW-OLD", "STALE"));
        // Ticket identity includes color within the trusted source scope.
        String redTicketId = red(fixture).getChannelInvoiceId();
        BlueInvoiceResultVo blue = results.handleInvoiceResult(result("FOLLOW-CURRENT", redTicketId));
        assertEquals(BlueInvoiceResultVo.Status.ACCEPTED, blue.getStatus());
        assertEquals(InvoiceStatus.COMPLETE, load(followUp).getInvoiceStatus());
        assertEquals(InvoiceStatus.DISCARD, load(fixture.original).getInvoiceStatus());
        assertEquals(MakeOutStatus.HAS_MAKE_OUT, loadOrder(order).getMakeOutStatus());
        assertEquals(followUp.getId(), loadOrder(order).getActiveInvoiceId());
        assertEquals(3, facts.count());
        assertCounts(1, 1);
    }

    private void assertOriginalRegistration(ReopenFixture fixture) {
        OrderApplyRecord order = loadOrder(fixture.order);
        assertEquals(fixture.order.getVersion(), order.getVersion());
        assertEquals(fixture.original.getId(), order.getActiveInvoiceId());
        assertEquals(GENERATION, order.getProcessingGeneration());
        assertEquals(MakeOutStatus.HAS_MAKE_OUT, order.getMakeOutStatus());
    }

    private void assertRedReview(Reason expected, RedInvoiceResultDto command) {
        InvoiceReopenVo outcome = reopen.confirmRed(command);
        assertEquals(Status.REVIEW_REQUIRED, outcome.getStatus());
        assertEquals(expected, outcome.getReason());
    }

    private static void assertCause(Throwable failure, String constraint) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (String.valueOf(cause.getMessage()).toLowerCase(Locale.ROOT).contains(constraint)) {
                return;
            }
        }
        fail("Database constraint not observed: " + constraint);
    }
}
