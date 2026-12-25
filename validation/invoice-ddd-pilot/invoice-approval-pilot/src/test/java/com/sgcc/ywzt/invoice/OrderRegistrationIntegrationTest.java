package com.sgcc.ywzt.invoice;

import com.fasterxml.jackson.databind.JsonNode;
import com.sgcc.ywzt.invoice.domain.applyrecord.MakeOutStatus;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyInvoiceItem;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationRules;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationTrade;
import com.sgcc.ywzt.invoice.domain.applyrecord.vo.OrderApplyRecordVo.Status;
import com.sgcc.ywzt.invoice.domain.applyrecord.vo.OrderApplyRecordVo;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.infrastructure.constants.OrderApplyErrorCode;
import com.sinogale.common.constants.ValidStatus;
import com.sinogale.common.exception.BusinessException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = PilotTestConfiguration.class)
public class OrderRegistrationIntegrationTest extends RegistrationTestSupport {
    @Test
    public void savesUnoccupiedRegistrationAndExactGroupedAmounts() throws Exception {
        OrderApplyRecordVo outcome = registration.handleOrderApply(trade(OU,
                line("04", "COUPON", "EXCLUDED", "0.10"),
                line("02", "WALLET", "G1", "20.129"),
                line("01", "WALLET", "G1", "10.001"),
                line("03", "WALLET", "G2", "1.00001")));

        OrderApplyRecord row = registrationRow(outcome);
        List<OrderApplyInvoiceItem> items = registrationItems.findByOrderApplyRecordIdOrderByGoodsCode(row.getId());

        assertEquals(Status.REGISTERED, outcome.getStatus());
        assertEquals(MakeOutStatus.NOT_MAKE_OUT, row.getMakeOutStatus());
        assertEquals(ValidStatus.VALID, row.getValidStatus());
        assertNull(row.getActiveInvoiceId());
        assertEquals(0, row.getProcessingGeneration());
        assertFalse(row.canComplete(1, 1, false));
        assertEquals(SOURCE, row.getBizSystemCode());
        assertEquals(TYPE, row.getTradeTypeCode());
        assertEquals("000Trade", row.getTradeFlowNo());
        assertEquals(OU, row.getOuCode());
        assertEquals("customer-1", row.getUserRef());
        assertEquals(TRADE_TIME, row.getTradeTime());
        assertEquals("CNY", row.getCurrencyCode());
        assertEquals("v1", row.getRuleVersion());
        assertEquals("seller-A", row.getSellerId());
        assertEquals("测试销方", row.getSellerName());
        assertEquals("31.13001", row.getMakeOutAmount());
        assertEquals("0.1", row.getUnMakeOutAmount());
        assertTrue(outcome.isInvoiceableAmount());
        assertEquals(2, items.size());
        assertEquals("G1", items.get(0).getGoodsCode());
        assertEquals("30.13", items.get(0).getAmount());
        assertEquals("001", items.get(0).getTaxCategoryCode());
        assertEquals("0.13", items.get(0).getTaxRate());
        BigDecimal itemTotal = items.stream().map(item -> new BigDecimal(item.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal(row.getMakeOutAmount()).compareTo(itemTotal));
        JsonNode snapshot = json.readTree(row.getSourcePayload());
        assertEquals("0.1", snapshot.get("payments").get(3).get("amount").asText());
        assertEquals("[\"01\",\"02\",\"03\"]", row.getMakeOutLineRefs());
        assertCounts(0, 0);
    }

    @Test
    public void rejectsMissingRuleDecisionsAndInvalidSourceDataBeforeWriting() {
        assertRegistrationError(OrderApplyErrorCode.SOURCE_FORBIDDEN,
                () -> registration.handleOrderApply(trade("OTHER-OU", line("01", "WALLET", "G1", "1"))));
        assertRegistrationError(OrderApplyErrorCode.PAYMENT_RULE_MISSING,
                () -> registration.handleOrderApply(trade(OU, line("01", "UNKNOWN", "G1", "1"))));
        assertRegistrationError(OrderApplyErrorCode.GOODS_RULE_MISSING,
                () -> registration.handleOrderApply(trade(OU, line("01", "WALLET", "MISSING", "1"))));
        assertRegistrationError(OrderApplyErrorCode.INVALID_INPUT,
                () -> trade(OU, line("01", "WALLET", "G1", "1"), line("01", "WALLET", "G2", "2")));
        assertRegistrationError(OrderApplyErrorCode.INVALID_INPUT,
                () -> trade(OU, line("01", "WALLET", "G1", "-1")));
        assertRegistrationError(OrderApplyErrorCode.INVALID_INPUT,
                () -> trade(OU, line("01", "WALLET", "G1", "0")));

        registrationRules.use(SOURCE, TYPE, OU,
                () -> new RegistrationRules("v1", null, "seller", Collections.emptyMap(), Collections.emptyMap()));
        assertRegistrationError(OrderApplyErrorCode.SELLER_MISSING,
                () -> registration.handleOrderApply(trade(OU, line("01", "WALLET", "G1", "1"))));
        registrationRules.reset();
        assertRegistrationError(OrderApplyErrorCode.RULES_MISSING,
                () -> registration.handleOrderApply(trade(OU, line("01", "WALLET", "G1", "1"))));

        assertEquals(0, registrations.count());
        assertEquals(0, registrationItems.count());
    }

    @Test
    public void reorderedEquivalentPaymentsReplayOriginalRuleSnapshot() {
        OrderApplyRecordVo first = registration.handleOrderApply(trade(OU,
                line("01", "WALLET", "G1", "10"), line("02", "COUPON", "EXCLUDED", "2")));
        Integer version = registrationRow(first).getVersion();
        registrationRules.use(SOURCE, TYPE, OU, () -> rules("v2", "seller-B", false));

        OrderApplyRecordVo replay = registration.handleOrderApply(trade(OU,
                line("02", "COUPON", "EXCLUDED", "2.00"), line("01", "WALLET", "G1", "10.000")));

        assertEquals(Status.ALREADY_REGISTERED, replay.getStatus());
        assertEquals(first.getRegistrationId(), replay.getRegistrationId());
        assertEquals("v1", replay.getRuleVersion());
        assertEquals("seller-A", replay.getSellerId());
        assertEquals("10", replay.getMakeOutAmount());
        assertEquals("2", replay.getUnMakeOutAmount());
        assertEquals(version, registrationRow(replay).getVersion());
        assertEquals(1, registrationRules.calls.get());
        assertEquals(1, registrationItems.count());
        registrationAccess.clearIdentity();
        assertRegistrationError(OrderApplyErrorCode.SOURCE_FORBIDDEN,
                () -> registration.handleOrderApply(trade(OU,
                        line("01", "WALLET", "G1", "10"), line("02", "COUPON", "EXCLUDED", "2"))));
    }

    @Test
    public void conflictingInputAndReplayPreserveTheCurrentInvoiceOwnership() {
        RegistrationTrade initial = trade(OU, line("01", "WALLET", "G1", "10"));
        OrderApplyRecordVo first = registration.handleOrderApply(initial);
        InvoiceRecord current = pending("ALREADY-APPLIED");
        sql.update("update order_apply_record set active_invoice_id=?, processing_generation=7, "
                + "make_out_status=2, version=version+1 where id=?", current.getId(), first.getRegistrationId());
        OrderApplyRecord before = registrationRow(first);
        registrationAccess.grant(SOURCE, TYPE, "OU-02");

        assertRegistrationError(OrderApplyErrorCode.TRADE_CONFLICT,
                () -> registration.handleOrderApply(trade(OU, line("01", "WALLET", "G1", "11"))));
        assertRegistrationError(OrderApplyErrorCode.TRADE_CONFLICT,
                () -> registration.handleOrderApply(trade("OU-02", line("01", "WALLET", "G1", "10"))));
        OrderApplyRecordVo replay = registration.handleOrderApply(initial);

        assertEquals(Status.ALREADY_REGISTERED, replay.getStatus());
        assertEquals(MakeOutStatus.MAKING, replay.getMakeOutStatus());
        assertEquals(current.getId(), registrationRow(first).getActiveInvoiceId());
        assertEquals(7, registrationRow(first).getProcessingGeneration());
        assertEquals(before.getVersion(), registrationRow(first).getVersion());
        assertEquals("10", registrationItems.findByOrderApplyRecordIdOrderByGoodsCode(first.getRegistrationId())
                .get(0).getAmount());
        assertEquals(1, registrationRules.calls.get());
    }

    @Test
    public void trustedSourceSeparatesSameTradeNumberAcrossPlatforms() {
        RegistrationTrade input = trade(OU, line("01", "WALLET", "G1", "10"));
        OrderApplyRecordVo first = registration.handleOrderApply(input);
        registrationAccess.authenticate("platform-B");
        assertRegistrationError(OrderApplyErrorCode.SOURCE_FORBIDDEN, () -> registration.handleOrderApply(input));
        registrationAccess.grant("platform-B", TYPE, OU);
        registrationRules.use("platform-B", TYPE, OU, () -> rules("v1", "seller-B", true));

        OrderApplyRecordVo second = registration.handleOrderApply(input);

        assertNotEquals(first.getRegistrationId(), second.getRegistrationId());
        assertEquals("platform-A", registrationRow(first).getBizSystemCode());
        assertEquals("platform-B", registrationRow(second).getBizSystemCode());
        assertEquals("seller-B", second.getSellerId());
        assertEquals(2, registrations.count());
        assertEquals(2, registrationItems.count());
    }

    @Test
    public void allExcludedPaymentsKeepARegistrationWithZeroInvoiceableAmount() {
        OrderApplyRecordVo outcome = registration.handleOrderApply(trade(OU,
                line("01", "COUPON", "EXCLUDED", "20.12")));

        assertEquals("0", outcome.getMakeOutAmount());
        assertEquals("20.12", outcome.getUnMakeOutAmount());
        assertFalse(outcome.isInvoiceableAmount());
        assertEquals("[]", registrationRow(outcome).getMakeOutLineRefs());
        assertEquals(1, registrations.count());
        assertEquals(0, registrationItems.count());
    }

    @Test
    public void secondItemFailureRollsBackTheRegistrationAndFirstItem() {
        RegistrationTrade input = trade(OU, line("01", "WALLET", "G1", "10"),
                line("02", "WALLET", "G2", "20"));
        sql.execute("alter table order_apply_invoice_item add constraint rg08_block_second check (goods_code <> 'G2')");
        try {
            BusinessException failure = assertRegistrationError(OrderApplyErrorCode.PERSISTENCE_FAILED,
                    () -> registration.handleOrderApply(input));
            StringBuilder messages = new StringBuilder();
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                messages.append(cause.getMessage()).append(' ');
            }
            assertTrue(messages.toString().toLowerCase(Locale.ROOT).contains("rg08_block_second"));
            assertEquals(0, registrations.count());
            assertEquals(0, registrationItems.count());
        } finally {
            sql.execute("alter table order_apply_invoice_item drop constraint rg08_block_second");
        }
        assertEquals(Status.REGISTERED, registration.handleOrderApply(input).getStatus());
        assertEquals(1, registrations.count());
        assertEquals(2, registrationItems.count());
    }
}
