package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceReopenVo.Status;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceReopenVo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = PilotTestConfiguration.class)
public class RedReopenConcurrencyTest extends RedReopenTestSupport {
    @Test
    public void concurrentRedConfirmationsShareOneCommittedFact() throws Exception {
        ReopenFixture fixture = preparingRed("A");

        List<InvoiceReopenVo> outcomes = compete(resultReads.afterInvoice, () -> reopen.confirmRed(red(fixture)));

        assertStatuses(outcomes, Status.RED_CONFIRMED, Status.ALREADY_CONFIRMED);
        assertEquals(outcomes.get(0).getRedFactId(), outcomes.get(1).getRedFactId());
        assertEquals(Integer.valueOf(fixture.original.getVersion() + 1), load(fixture.original).getVersion());
        assertEquals(2, facts.count());
        assertEquals(1, invoices.count());
    }

    @Test
    public void concurrentResumesCreateOneApplicationAndTransferOnlyOnce() throws Exception {
        ReopenFixture fixture = preparingRed("A");
        reopen.confirmRed(red(fixture));

        List<InvoiceReopenVo> outcomes = compete(resultReads.afterFlow,
                () -> reopen.resumeFollowUp(fixture.request.getReopenRequestId()));

        assertStatuses(outcomes, Status.FOLLOW_UP_CREATED, Status.ALREADY_CREATED);
        Long followUp = outcomes.get(0).getFollowUpInvoiceId();
        assertEquals(followUp, outcomes.get(1).getFollowUpInvoiceId());
        assertEquals(followUp, loadRequest(fixture).getFollowUpInvoiceId());
        OrderApplyRecord order = loadOrder(fixture.order);
        assertEquals(followUp, order.getActiveInvoiceId());
        assertEquals(GENERATION + 1, order.getProcessingGeneration());
        assertEquals(Integer.valueOf(fixture.order.getVersion() + 1), order.getVersion());
        assertEquals(2, invoices.count());
    }

    private static void assertStatuses(List<InvoiceReopenVo> outcomes, Status winner, Status replay) {
        assertEquals(1, outcomes.stream().filter(outcome -> outcome.getStatus() == winner).count());
        assertEquals(1, outcomes.stream().filter(outcome -> outcome.getStatus() == replay).count());
    }

    private List<InvoiceReopenVo> compete(ThreadLocal<Runnable> hook, Supplier<InvoiceReopenVo> operation)
            throws Exception {
        CyclicBarrier readBarrier = new CyclicBarrier(2);
        ExecutorService workers = Executors.newFixedThreadPool(2);
        try {
            Future<InvoiceReopenVo> first = workers.submit(() -> attempt(hook, operation, readBarrier));
            Future<InvoiceReopenVo> second = workers.submit(() -> attempt(hook, operation, readBarrier));
            return Arrays.asList(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS));
        } finally {
            workers.shutdownNow();
            assertTrue(workers.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    private InvoiceReopenVo attempt(ThreadLocal<Runnable> hook, Supplier<InvoiceReopenVo> operation,
                                     CyclicBarrier readBarrier) {
        resultSource.authenticate(SCOPE);
        continuation.authenticate();
        hook.set(() -> {
            try {
                readBarrier.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException failure) {
                Thread.currentThread().interrupt();
                throw new AssertionError(failure);
            } catch (Exception failure) {
                throw new AssertionError(failure);
            }
        });
        try {
            return operation.get();
        } finally {
            hook.remove();
            resultSource.clearIdentity();
            continuation.clearIdentity();
        }
    }
}
