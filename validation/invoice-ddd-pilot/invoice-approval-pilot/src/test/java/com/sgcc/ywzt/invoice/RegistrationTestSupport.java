package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.applyrecord.domainservice.OrderApplyRecordDomainService;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationRules;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationTrade;
import com.sgcc.ywzt.invoice.domain.applyrecord.repository.OrderApplyInvoiceItemRepository;
import com.sgcc.ywzt.invoice.domain.applyrecord.repository.OrderApplyRecordRepository;
import com.sgcc.ywzt.invoice.domain.applyrecord.vo.OrderApplyRecordVo;
import com.sgcc.ywzt.invoice.infrastructure.constants.OrderApplyErrorCode;
import com.sinogale.common.exception.BusinessException;
import org.junit.Before;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public abstract class RegistrationTestSupport extends ApprovalTestSupport {
    static final String SOURCE = "platform-A";
    static final String TYPE = "CHARGE";
    static final String OU = "OU-01";
    static final Instant TRADE_TIME = Instant.parse("2026-11-06T01:02:03Z");

    @Autowired OrderApplyRecordDomainService registration;
    @Autowired OrderApplyRecordRepository registrations;
    @Autowired OrderApplyInvoiceItemRepository registrationItems;
    @Autowired RegistrationTestAdapters.Access registrationAccess;
    @Autowired RegistrationTestAdapters.Rules registrationRules;
    @Autowired PilotTestConfiguration.ResultReadBarriers reads;

    @Before
    public void resetRegistrationFixtures() {
        registrationItems.deleteAllInBatch();
        registrations.deleteAllInBatch();
        registrationAccess.reset();
        registrationRules.reset();
        registrationAccess.grant(SOURCE, TYPE, OU);
        registrationAccess.authenticate(SOURCE);
        registrationRules.use(SOURCE, TYPE, OU, () -> rules("v1", "seller-A", true));
    }

    static RegistrationRules rules(String version, String seller, boolean walletEligible) {
        Map<String, Boolean> flags = new HashMap<>();
        flags.put("WALLET", walletEligible);
        flags.put("COUPON", false);
        Map<String, RegistrationRules.GoodsRule> goods = new HashMap<>();
        goods.put("G1", new RegistrationRules.GoodsRule("001", "0.1300"));
        goods.put("G2", new RegistrationRules.GoodsRule("002", "0.06"));
        return new RegistrationRules(version, seller, "测试销方", flags, goods);
    }

    static RegistrationTrade trade(String organization, RegistrationTrade.Payment... payments) {
        return new RegistrationTrade(TYPE, "000Trade", organization, "customer-1",
                TRADE_TIME, "CNY", Arrays.asList(payments));
    }

    static RegistrationTrade.Payment line(String ref, String type, String goods, String amount) {
        return new RegistrationTrade.Payment(ref, type, goods, amount);
    }

    OrderApplyRecord registrationRow(OrderApplyRecordVo outcome) {
        return registrations.findById(outcome.getRegistrationId()).get();
    }

    static BusinessException assertRegistrationError(OrderApplyErrorCode expected, Runnable call) {
        try {
            call.run();
            fail("Expected " + expected);
            return null;
        } catch (BusinessException failure) {
            assertEquals(expected, failure.getMsg());
            return failure;
        }
    }
}
