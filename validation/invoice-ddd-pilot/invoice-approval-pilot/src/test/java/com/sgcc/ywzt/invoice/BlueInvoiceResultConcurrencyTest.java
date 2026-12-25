package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.applyrecord.MakeOutStatus;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.dto.BlueInvoiceResultDto;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.BlueInvoiceResultVo.Reason;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.BlueInvoiceResultVo.Status;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.BlueInvoiceResultVo;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = PilotTestConfiguration.class)
public class BlueInvoiceResultConcurrencyTest extends BlueResultTestSupport {
    @Test
    public void simultaneousIdenticalResultsShareOneFact() throws Exception {
        InvoiceRecord invoice = approved("A");
        OrderApplyRecord order = activeOrder(invoice);
        bind("REQ-1", invoice, order, GENERATION, true);

        List<BlueInvoiceResultVo> outcomes = compete(result("REQ-1", "T-1"), result("REQ-1", "T-1"));

        assertEquals(1, outcomes.stream().filter(o -> o.getStatus() == Status.ACCEPTED).count());
        assertEquals(1, outcomes.stream().filter(o -> o.getStatus() == Status.ALREADY_ACCEPTED).count());
        assertEquals(outcomes.get(0).getFactId(), outcomes.get(1).getFactId());
        assertEquals(Integer.valueOf(invoice.getVersion() + 1), load(invoice).getVersion());
        assertEquals(Integer.valueOf(order.getVersion() + 1), loadOrder(order).getVersion());
        assertEquals(1, facts.count());
    }

    @Test
    public void simultaneousDifferentTicketsForOneRequestLeaveOneAcceptedFact() throws Exception {
        InvoiceRecord invoice = approved("A");
        bind("REQ-1", invoice, activeOrder(invoice), GENERATION, true);

        List<BlueInvoiceResultVo> outcomes = compete(result("REQ-1", "T-1"), result("REQ-1", "T-2"));

        assertWinnerAndConflict(outcomes, Reason.REQUEST_HAS_ANOTHER_TICKET);
        assertEquals(1, facts.count());
    }

    @Test
    public void concurrentReuseOfOneTicketAcrossBindingsRollsBackBothLosingRoots() throws Exception {
        InvoiceRecord first = approved("A");
        InvoiceRecord second = approved("B");
        OrderApplyRecord firstOrder = activeOrder(first);
        OrderApplyRecord secondOrder = activeOrder(second);
        bind("REQ-1", first, firstOrder, GENERATION, true);
        bind("REQ-2", second, secondOrder, GENERATION, true);

        List<BlueInvoiceResultVo> outcomes = compete(result("REQ-1", "T-1"), result("REQ-2", "T-1"));

        BlueInvoiceResultVo winner = assertWinnerAndConflict(outcomes, Reason.TICKET_BOUND_ELSEWHERE);
        boolean firstWon = first.getId().equals(winner.getInvoiceRecordId());
        InvoiceRecord loser = firstWon ? second : first;
        OrderApplyRecord losingOrder = firstWon ? secondOrder : firstOrder;
        assertEquals(InvoiceStatus.WAITING, load(loser).getInvoiceStatus());
        assertEquals(MakeOutStatus.MAKING, loadOrder(losingOrder).getMakeOutStatus());
        assertEquals(loser.getVersion(), load(loser).getVersion());
        assertEquals(losingOrder.getVersion(), loadOrder(losingOrder).getVersion());
        assertEquals(1, facts.count());
    }

    @Test
    public void ownershipChangeAfterReadForcesTheOldResultTransactionToRollBack() throws Exception {
        InvoiceRecord old = approved("A");
        InvoiceRecord current = approved("B");
        OrderApplyRecord order = activeOrder(old);
        bind("REQ-1", old, order, GENERATION, true);
        BlueInvoiceResultDto command = result("REQ-1", "T-1");
        CountDownLatch read = new CountDownLatch(1);
        CountDownLatch changed = new CountDownLatch(1);
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<?> outcome = worker.submit(() -> {
                resultSource.authenticate(SCOPE);
                resultReads.afterOrder.set(() -> {
                    read.countDown();
                    try {
                        assertTrue(changed.await(5, TimeUnit.SECONDS));
                    } catch (InterruptedException failure) {
                        Thread.currentThread().interrupt();
                        throw new AssertionError(failure);
                    }
                });
                try {
                    assertResultError(InvoiceResultErrorCode.RETRY_REQUIRED, () -> results.handleInvoiceResult(command));
                } finally {
                    resultReads.afterOrder.remove();
                    resultSource.clearIdentity();
                }
            });
            assertTrue(read.await(5, TimeUnit.SECONDS));
            assertEquals(1, sql.update("update order_apply_record set active_invoice_id=?, "
                    + "processing_generation=?, version=version+1 where id=?", current.getId(),
                    GENERATION + 1, order.getId()));
            changed.countDown();
            outcome.get(15, TimeUnit.SECONDS);
        } finally {
            changed.countDown();
            worker.shutdownNow();
            assertTrue(worker.awaitTermination(10, TimeUnit.SECONDS));
        }

        assertEquals(old.getVersion(), load(old).getVersion());
        assertEquals(InvoiceStatus.WAITING, load(old).getInvoiceStatus());
        assertEquals(current.getId(), loadOrder(order).getActiveInvoiceId());
        assertEquals(GENERATION + 1, loadOrder(order).getProcessingGeneration());
        assertEquals(MakeOutStatus.MAKING, loadOrder(order).getMakeOutStatus());
        assertEquals(0, facts.count());
        assertReview(Reason.STALE_OWNERSHIP, command);
    }

    private static BlueInvoiceResultVo assertWinnerAndConflict(List<BlueInvoiceResultVo> outcomes,
                                                                    Reason reason) {
        BlueInvoiceResultVo winner = outcomes.stream().filter(o -> o.getStatus() == Status.ACCEPTED)
                .findFirst().get();
        BlueInvoiceResultVo conflict = outcomes.stream().filter(o -> o.getStatus() == Status.REVIEW_REQUIRED)
                .findFirst().get();
        assertEquals(reason, conflict.getReason());
        return winner;
    }

    private List<BlueInvoiceResultVo> compete(BlueInvoiceResultDto first, BlueInvoiceResultDto second)
            throws Exception {
        CyclicBarrier afterRootRead = new CyclicBarrier(2);
        ExecutorService workers = Executors.newFixedThreadPool(2);
        try {
            Future<BlueInvoiceResultVo> a = workers.submit(() -> attempt(first, afterRootRead));
            Future<BlueInvoiceResultVo> b = workers.submit(() -> attempt(second, afterRootRead));
            return Arrays.asList(a.get(15, TimeUnit.SECONDS), b.get(15, TimeUnit.SECONDS));
        } finally {
            workers.shutdownNow();
            assertTrue(workers.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    private BlueInvoiceResultVo attempt(BlueInvoiceResultDto command, CyclicBarrier afterRootRead) {
        resultSource.authenticate(SCOPE);
        resultReads.afterInvoice.set(() -> {
            try {
                afterRootRead.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException failure) {
                Thread.currentThread().interrupt();
                throw new AssertionError(failure);
            } catch (Exception failure) {
                throw new AssertionError(failure);
            }
        });
        try {
            return results.handleInvoiceResult(command);
        } finally {
            resultReads.afterInvoice.remove();
            resultSource.clearIdentity();
        }
    }
}
