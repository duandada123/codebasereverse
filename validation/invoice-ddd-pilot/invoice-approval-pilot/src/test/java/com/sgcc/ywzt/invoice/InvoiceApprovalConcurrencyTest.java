package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.invoicerecord.AuditStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceAuditVo;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceAuditErrorCode;
import com.sinogale.common.exception.BusinessException;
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

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = PilotTestConfiguration.class)
public class InvoiceApprovalConcurrencyTest extends ApprovalTestSupport {
    @Test
    public void differentKeysCompetingForOneRoundCommitOnce() throws Exception {
        InvoiceRecord row = pending("A");
        List<Object> results = compete(row, "one", row, "two");
        assertTrue(results.contains(InvoiceAuditErrorCode.CONCURRENT_APPROVAL));
        assertEquals(1, results.stream().filter(InvoiceAuditVo.class::isInstance).count());
        assertEquals(AuditStatus.REVIEW_PASS, load(row).getAuditStatus());
        assertEquals(Integer.valueOf(row.getVersion() + 1), load(row).getVersion());
        assertCounts(1, 1);
    }

    @Test
    public void simultaneousReplayReturnsTheWinningDecision() throws Exception {
        InvoiceRecord row = pending("A");
        List<Object> results = compete(row, "same", row, "same");
        assertTrue(results.toString(), results.stream().allMatch(InvoiceAuditVo.class::isInstance));
        InvoiceAuditVo first = (InvoiceAuditVo) results.get(0);
        InvoiceAuditVo other = (InvoiceAuditVo) results.get(1);
        assertEquals(first.getDecisionId(), other.getDecisionId());
        assertEquals(first.getEventId(), other.getEventId());
        assertCounts(1, 1);
    }

    @Test
    public void concurrentReuseOfOneKeyAcrossTargetsRollsBackTheLoser() throws Exception {
        InvoiceRecord first = pending("A");
        InvoiceRecord other = pending("B");
        List<Object> results = compete(first, "same", other, "same");
        assertTrue(results.toString(), results.contains(InvoiceAuditErrorCode.IDEMPOTENCY_CONFLICT));
        InvoiceAuditVo winner = results.stream().filter(InvoiceAuditVo.class::isInstance)
                .map(InvoiceAuditVo.class::cast).findFirst().get();
        InvoiceRecord loser = winner.getInvoiceId() == first.getId() ? other : first;
        assertEquals(AuditStatus.UNDER_REVIEW, load(loser).getAuditStatus());
        assertCounts(1, 1);
    }

    private List<Object> compete(InvoiceRecord first, String firstKey, InvoiceRecord second, String secondKey)
            throws Exception {
        CyclicBarrier initialRead = new CyclicBarrier(2);
        ExecutorService workers = Executors.newFixedThreadPool(2);
        try {
            Future<Object> a = workers.submit(() -> attempt(first, firstKey, initialRead));
            Future<Object> b = workers.submit(() -> attempt(second, secondKey, initialRead));
            return Arrays.asList(a.get(15, TimeUnit.SECONDS), b.get(15, TimeUnit.SECONDS));
        } finally {
            workers.shutdownNow();
            assertTrue(workers.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    private Object attempt(InvoiceRecord invoice, String key, CyclicBarrier initialRead) {
        access.authenticate();
        access.afterAuthorization.set(() -> {
            try {
                initialRead.await(5, TimeUnit.SECONDS);
            } catch (Exception failure) {
                throw new AssertionError(failure);
            }
        });
        try {
            return approve(invoice, key);
        } catch (BusinessException failure) {
            return failure.getMsg();
        } finally {
            access.clearIdentity();
            access.afterAuthorization.remove();
        }
    }
}
