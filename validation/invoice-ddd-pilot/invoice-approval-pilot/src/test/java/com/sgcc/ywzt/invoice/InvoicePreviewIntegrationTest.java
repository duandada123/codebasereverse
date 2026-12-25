package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.applyrecord.MakeOutStatus;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationTrade;
import com.sgcc.ywzt.invoice.domain.applyrecord.vo.OrderApplyRecordVo;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceType;
import com.sgcc.ywzt.invoice.domain.invoicerecord.domainservice.InvoiceRecordDomainService;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoicePreviewItemRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoicePreviewRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoicePreviewVo;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoicePreviewErrorCode;
import com.sinogale.common.exception.BusinessException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = PilotTestConfiguration.class)
public class InvoicePreviewIntegrationTest extends RegistrationTestSupport {
    @Autowired InvoiceRecordDomainService previewService;
    @Autowired InvoicePreviewRepository previews;
    @Autowired InvoicePreviewItemRepository previewItems;
    @Autowired PreviewTestAccess previewAccess;

    @Before
    public void resetPreviewFixtures() {
        previewItems.deleteAllInBatch();
        previews.deleteAllInBatch();
        previewAccess.reset();
        previewAccess.authenticate();
    }

    @Test
    public void createsAndReadsTheSavedPreviewWithoutChangingRegistrationOrFormalRecords() {
        OrderApplyRecordVo trade = registerTwoItems();
        OrderApplyRecord before = registrationRow(trade);

        InvoicePreviewVo result = create(trade);
        previewAccess.previews.add(result.getPreviewId());
        InvoicePreviewVo saved = previewService.getPreviewInvoice(result.getPreviewId());
        assertEquals(result.getPreviewId(), saved.getPreviewId());
        assertEquals(trade.getRegistrationId(), saved.getRegistrationId());
        assertEquals("PREVIEW", saved.getStyle());
        assertEquals(InvoiceType.ELECTRONIC_INVOICE, saved.getInvoiceType());
        assertEquals("测试购方", saved.getBuyerName());
        assertEquals("seller-A", saved.getSellerId());
        assertEquals("测试销方", saved.getSellerName());
        assertEquals("v1", saved.getRuleVersion());
        assertEquals("CNY", saved.getCurrencyCode());
        assertEquals("30.13001", saved.getAmount());
        assertEquals(2, saved.getItems().size());
        assertEquals("G1", saved.getItems().get(0).getGoodsCode());
        assertEquals("10.13", saved.getItems().get(0).getAmount());
        assertEquals("001", saved.getItems().get(0).getTaxCategoryCode());
        assertEquals("0.13", saved.getItems().get(0).getTaxRate());
        BigDecimal total = saved.getItems().stream().map(item -> new BigDecimal(item.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(new BigDecimal(saved.getAmount()), total);
        assertEquals(2, previewItems.findByPreviewIdOrderByGoodsCode(result.getPreviewId()).size());
        assertUnoccupied(before, registrationRow(trade));
        assertEquals(0, invoices.count());
        assertCounts(0, 0);
    }

    @Test
    public void checksOperationAndObjectScopeForCreationAndReading() {
        OrderApplyRecordVo trade = registerTwoItems();
        previewAccess.clearIdentity();
        assertPreviewError(InvoicePreviewErrorCode.NOT_ACCESSIBLE, () -> create(trade));
        previewAccess.authenticate();
        previewAccess.createAllowed = false;
        assertPreviewError(InvoicePreviewErrorCode.NOT_ACCESSIBLE, () -> create(trade));
        previewAccess.createAllowed = true;
        previewAccess.registrations.clear();
        assertPreviewError(InvoicePreviewErrorCode.NOT_ACCESSIBLE, () -> create(trade));
        assertNoPreviews();

        previewAccess.registrations.add(trade.getRegistrationId());
        long previewId = create(trade).getPreviewId();
        assertPreviewError(InvoicePreviewErrorCode.NOT_ACCESSIBLE, () -> previewService.getPreviewInvoice(previewId));
        previewAccess.previews.add(previewId);
        previewAccess.readAllowed = false;
        assertPreviewError(InvoicePreviewErrorCode.NOT_ACCESSIBLE, () -> previewService.getPreviewInvoice(previewId));
        previewAccess.readAllowed = true;
        assertPreviewError(InvoicePreviewErrorCode.NOT_ACCESSIBLE, () -> previewService.getPreviewInvoice(Long.MAX_VALUE));
        previewAccess.registrations.clear();
        assertPreviewError(InvoicePreviewErrorCode.NOT_ACCESSIBLE, () -> previewService.getPreviewInvoice(previewId));
        assertEquals(1, previews.count());
        assertEquals(2, previewItems.count());
    }

    @Test
    public void rejectsInvalidInputAndIneligibleOrMissingRegistrations() {
        OrderApplyRecordVo trade = registerTwoItems();
        long id = trade.getRegistrationId();
        previewAccess.registrations.add(Long.MAX_VALUE);
        assertPreviewError(InvoicePreviewErrorCode.NOT_ACCESSIBLE,
                () -> previewService.previewInvoice(Long.MAX_VALUE, InvoiceType.ELECTRONIC_INVOICE, "购方"));
        assertPreviewError(InvoicePreviewErrorCode.INVALID_INPUT, () -> previewService.previewInvoice(id, InvoiceType.SPECIAL_INVOICE, "购方"));
        assertPreviewError(InvoicePreviewErrorCode.INVALID_INPUT, () -> previewService.previewInvoice(id, InvoiceType.ELECTRONIC_INVOICE, "  "));
        sql.update("update order_apply_record set valid_status=0 where id=?", id);
        assertPreviewError(InvoicePreviewErrorCode.REGISTRATION_INELIGIBLE, () -> create(trade));
        sql.update("update order_apply_record set valid_status=1, make_out_status=3 where id=?", id);
        assertPreviewError(InvoicePreviewErrorCode.REGISTRATION_INELIGIBLE, () -> create(trade));
        assertNoPreviews();
    }

    @Test
    public void rejectsZeroAmountAndMissingOrInconsistentSourceItems() {
        OrderApplyRecordVo zero = register(line("01", "COUPON", "EXCLUDED", "7"));
        assertPreviewError(InvoicePreviewErrorCode.NO_INVOICEABLE_AMOUNT, () -> create(zero));
        OrderApplyRecordVo trade = registerTwoItems();
        sql.update("delete from order_apply_invoice_item where order_apply_record_id=? and goods_code='G2'",
                trade.getRegistrationId());
        assertPreviewError(InvoicePreviewErrorCode.INVALID_SNAPSHOT, () -> create(trade));
        sql.update("delete from order_apply_invoice_item where order_apply_record_id=?", trade.getRegistrationId());
        assertPreviewError(InvoicePreviewErrorCode.INVALID_SNAPSHOT, () -> create(trade));
        assertNoPreviews();
    }

    @Test
    public void preservesSavedPreviewsAcrossRuleChangesAndLaterOccupation() {
        OrderApplyRecordVo trade = registerTwoItems();
        InvoicePreviewVo first = create(trade);
        registrationRules.use(SOURCE, TYPE, OU, () -> rules("v2", "seller-B", false));
        InvoicePreviewVo second = previewService.previewInvoice(trade.getRegistrationId(), InvoiceType.ELECTRONIC_INVOICE, "新抬头");
        assertNotEquals(first.getPreviewId(), second.getPreviewId());
        assertEquals("seller-A", second.getSellerId());
        assertEquals("v1", second.getRuleVersion());
        assertEquals(first.getAmount(), second.getAmount());
        assertEquals(1, registrationRules.calls.get());

        long invoiceId = pending("preview-then-occupied").getId();
        sql.update("update order_apply_record set active_invoice_id=?, processing_generation=1, "
                + "make_out_status=2, version=version+1 where id=?", invoiceId, trade.getRegistrationId());
        assertPreviewError(InvoicePreviewErrorCode.REGISTRATION_INELIGIBLE, () -> create(trade));
        previewAccess.previews.add(first.getPreviewId());
        InvoicePreviewVo saved = previewService.getPreviewInvoice(first.getPreviewId());
        assertEquals("测试购方", saved.getBuyerName());
        assertEquals(first.getAmount(), saved.getAmount());
        assertEquals(Long.valueOf(invoiceId), registrationRow(trade).getActiveInvoiceId());
        assertEquals(2, previews.count());
        assertEquals(4, previewItems.count());
    }

    @Test
    public void rollsBackThePreviewHeaderAndFirstItemWhenTheSecondItemFails() {
        OrderApplyRecordVo trade = registerTwoItems();
        OrderApplyRecord before = registrationRow(trade);
        sql.execute("alter table invoice_preview_item add constraint pv06_block_second check (goods_code <> 'G2')");
        try {
            BusinessException failure = assertPreviewError(InvoicePreviewErrorCode.PERSISTENCE_FAILED, () -> create(trade));
            assertTrue(failure.getCause().getMessage().toLowerCase(Locale.ROOT).contains("pv06_block_second"));
            assertNoPreviews();
            assertUnoccupied(before, registrationRow(trade));
        } finally {
            sql.execute("alter table invoice_preview_item drop constraint pv06_block_second");
        }
        assertEquals(2, create(trade).getItems().size());
        assertEquals(1, previews.count());
        assertEquals(2, previewItems.count());
    }

    @Test
    public void blocksCompetingRegistrationUpdatesUntilThePreviewCommits() throws Exception {
        OrderApplyRecordVo trade = registerTwoItems();
        OrderApplyRecord before = registrationRow(trade);
        long registrationId = trade.getRegistrationId();
        long invoiceId = pending("preview-lock-competitor").getId();
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch finishPreview = new CountDownLatch(1);
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<InvoicePreviewVo> result = worker.submit(() -> {
                previewAccess.authenticate();
                reads.afterPreviewLock.set(() -> {
                    locked.countDown();
                    await(finishPreview);
                });
                try {
                    return create(trade);
                } finally {
                    reads.afterPreviewLock.remove();
                    previewAccess.clearIdentity();
                }
            });
            await(locked);
            try {
                attemptCompetingUpdate(registrationId, invoiceId);
                fail("A competing connection updated the locked registration");
            } catch (DataAccessException failure) {
                assertTrue(failure.getCause() instanceof SQLException);
                assertEquals(50200, ((SQLException) failure.getCause()).getErrorCode());
            } finally {
                finishPreview.countDown();
            }
            assertEquals(2, result.get(10, TimeUnit.SECONDS).getItems().size());
            assertUnoccupied(before, registrationRow(trade));
            assertEquals(1, attemptCompetingUpdate(registrationId, invoiceId));
            assertPreviewError(InvoicePreviewErrorCode.REGISTRATION_INELIGIBLE, () -> create(trade));
            assertEquals(1, previews.count());
        } finally {
            finishPreview.countDown();
            worker.shutdownNow();
        }
    }

    private int attemptCompetingUpdate(long registrationId, long invoiceId) {
        return sql.execute((ConnectionCallback<Integer>) connection -> {
            try (Statement settings = connection.createStatement()) {
                settings.execute("set lock_timeout 250");
                try (PreparedStatement update = connection.prepareStatement(
                        "update order_apply_record set active_invoice_id=?, processing_generation=1, "
                                + "make_out_status=2, version=version+1 where id=?")) {
                    update.setLong(1, invoiceId);
                    update.setLong(2, registrationId);
                    return update.executeUpdate();
                } finally {
                    settings.execute("set lock_timeout 5000");
                }
            }
        });
    }

    private OrderApplyRecordVo registerTwoItems() {
        return register(line("01", "WALLET", "G1", "10.13"), line("02", "WALLET", "G2", "20.00001"));
    }

    private OrderApplyRecordVo register(RegistrationTrade.Payment... payments) {
        RegistrationTrade input = new RegistrationTrade(TYPE, "preview-" + registrations.count(), OU, "customer-1",
                TRADE_TIME, "CNY", java.util.Arrays.asList(payments));
        OrderApplyRecordVo trade = registration.handleOrderApply(input);
        previewAccess.registrations.add(trade.getRegistrationId());
        return trade;
    }

    private InvoicePreviewVo create(OrderApplyRecordVo trade) {
        return previewService.previewInvoice(trade.getRegistrationId(), InvoiceType.ELECTRONIC_INVOICE, "测试购方");
    }

    private void assertNoPreviews() {
        assertEquals(0, previews.count());
        assertEquals(0, previewItems.count());
    }

    private static void assertUnoccupied(OrderApplyRecord before, OrderApplyRecord after) {
        assertEquals(MakeOutStatus.NOT_MAKE_OUT, after.getMakeOutStatus());
        assertNull(after.getActiveInvoiceId());
        assertEquals(0, after.getProcessingGeneration());
        assertEquals(before.getVersion(), after.getVersion());
    }

    private static BusinessException assertPreviewError(InvoicePreviewErrorCode expected, Runnable operation) {
        try {
            operation.run();
            fail("Expected " + expected);
            return null;
        } catch (BusinessException failure) {
            assertEquals(expected, failure.getMsg());
            return failure;
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            assertTrue("Timed out waiting for preview test barrier", latch.await(10, TimeUnit.SECONDS));
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new AssertionError(failure);
        }
    }
}
