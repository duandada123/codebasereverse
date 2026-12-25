package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationTrade;
import com.sgcc.ywzt.invoice.domain.applyrecord.vo.OrderApplyRecordVo.Status;
import com.sgcc.ywzt.invoice.domain.applyrecord.vo.OrderApplyRecordVo;
import com.sgcc.ywzt.invoice.infrastructure.constants.OrderApplyErrorCode;
import com.sinogale.common.exception.BusinessException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = PilotTestConfiguration.class)
public class OrderRegistrationConcurrencyTest extends RegistrationTestSupport {
    @Test
    public void simultaneousIdenticalRequestsReturnOneRegistrationAndOneReplay() throws Exception {
        RegistrationTrade input = trade(OU, line("01", "WALLET", "G1", "10"));
        List<Object> results = race(input, input);
        OrderApplyRecordVo first = (OrderApplyRecordVo) results.get(0);
        OrderApplyRecordVo second = (OrderApplyRecordVo) results.get(1);
        List<Status> statuses = Arrays.asList(first.getStatus(), second.getStatus());
        assertTrue(statuses.containsAll(Arrays.asList(Status.REGISTERED, Status.ALREADY_REGISTERED)));
        assertEquals(first.getRegistrationId(), second.getRegistrationId());
        assertEquals("10", first.getMakeOutAmount());
        assertEquals(first.getMakeOutAmount(), second.getMakeOutAmount());
        assertEquals(1, registrations.count());
        assertEquals(1, registrationItems.count());
    }

    @Test
    public void simultaneousDifferentRequestsReturnOneRegistrationAndOneConflict() throws Exception {
        RegistrationTrade first = trade(OU, line("01", "WALLET", "G1", "10"));
        RegistrationTrade second = trade(OU, line("01", "WALLET", "G1", "12"));
        List<Object> results = race(first, second);
        int winnerIndex = results.get(0) instanceof OrderApplyRecordVo ? 0 : 1;
        OrderApplyRecordVo winner = (OrderApplyRecordVo) results.get(winnerIndex);
        String expectedAmount = winnerIndex == 0 ? "10" : "12";
        assertEquals(Status.REGISTERED, winner.getStatus());
        assertEquals(OrderApplyErrorCode.TRADE_CONFLICT, results.get(1 - winnerIndex));
        assertEquals(expectedAmount, registrationRow(winner).getMakeOutAmount());
        assertEquals(expectedAmount, registrationItems.findByOrderApplyRecordIdOrderByGoodsCode(
                winner.getRegistrationId()).get(0).getAmount());
        assertEquals(1, registrations.count());
        assertEquals(1, registrationItems.count());
    }

    private List<Object> race(RegistrationTrade first, RegistrationTrade second) throws Exception {
        ExecutorService workers = Executors.newFixedThreadPool(2);
        CyclicBarrier bothReadMissing = new CyclicBarrier(2);
        try {
            Future<Object> firstResult = workers.submit(attempt(first, bothReadMissing));
            Future<Object> secondResult = workers.submit(attempt(second, bothReadMissing));
            return Arrays.asList(firstResult.get(15, TimeUnit.SECONDS), secondResult.get(15, TimeUnit.SECONDS));
        } finally {
            workers.shutdownNow();
        }
    }

    private Callable<Object> attempt(RegistrationTrade trade, CyclicBarrier bothReadMissing) {
        return () -> {
            registrationAccess.authenticate(SOURCE);
            reads.afterRegistration.set(() -> {
                reads.afterRegistration.remove();
                try {
                    bothReadMissing.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError("Concurrent registration interrupted", failure);
                } catch (Exception failure) {
                    throw new AssertionError("Both requests must read before either writes", failure);
                }
            });
            try {
                return registration.handleOrderApply(trade);
            } catch (BusinessException failure) {
                return failure.getMsg();
            } finally {
                reads.afterRegistration.remove();
                registrationAccess.clearIdentity();
            }
        };
    }
}
