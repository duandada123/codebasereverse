package com.sgcc.ywzt.invoice.domain.applyrecord.domainservice;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.applyrecord.application.IOrderApplyRecordService;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationPlan;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationRules;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationTrade;
import com.sgcc.ywzt.invoice.domain.applyrecord.repository.OrderApplyRecordRepository;
import com.sgcc.ywzt.invoice.domain.applyrecord.vo.OrderApplyRecordVo;
import com.sgcc.ywzt.invoice.infrastructure.constants.OrderApplyErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.facade.OrderRegistrationAccessPolicy;
import com.sgcc.ywzt.invoice.infrastructure.facade.RegistrationRuleProvider;
import com.sgcc.ywzt.invoice.infrastructure.utils.JpaWriteConflictUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderApplyRecordDomainService {
    private final OrderApplyRecordRepository orders;
    private final IOrderApplyRecordService orderApplyRecordService;
    private final OrderRegistrationAccessPolicy access;
    private final RegistrationRuleProvider ruleProvider;
    private final ObjectMapper json;
    private final TransactionTemplate transaction;

    public OrderApplyRecordDomainService(OrderApplyRecordRepository orders,
                                         IOrderApplyRecordService orderApplyRecordService,
                                         OrderRegistrationAccessPolicy access, RegistrationRuleProvider ruleProvider,
                                         ObjectMapper json, PlatformTransactionManager manager) {
        this.orders = orders;
        this.orderApplyRecordService = orderApplyRecordService;
        this.access = access;
        this.ruleProvider = ruleProvider;
        this.json = json;
        this.transaction = new TransactionTemplate(manager);
        this.transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
    }

    @Transactional(propagation = Propagation.NEVER)
    public OrderApplyRecordVo handleOrderApply(RegistrationTrade trade) {
        if (trade == null) {
            throw OrderApplyErrorCode.INVALID_INPUT.failure();
        }
        String source = RegistrationTrade.requireIdentifier(access.requireSource(trade.getTradeTypeCode(), trade.getOuCode()));
        String payload = canonicalPayload(trade);
        try {
            return transaction.execute(status -> registerInTransaction(source, trade, payload));
        } catch (DataAccessException | TransactionException failure) {
            if (!JpaWriteConflictUtils.matches(failure, "uk_order_source_trade")) {
                throw OrderApplyErrorCode.PERSISTENCE_FAILED.failure(failure);
            }
            return transaction.execute(status -> {
                OrderApplyRecord winner = find(source, trade);
                if (winner == null) {
                    throw OrderApplyErrorCode.RETRY_REQUIRED.failure(failure);
                }
                return replay(winner, source, trade, payload);
            });
        }
    }

    private OrderApplyRecordVo registerInTransaction(String source, RegistrationTrade trade, String payload) {
        OrderApplyRecord existing = find(source, trade);
        if (existing != null) {
            return replay(existing, source, trade, payload);
        }

        RegistrationRules rules = ruleProvider.resolve(source, trade)
                .orElseThrow(OrderApplyErrorCode.RULES_MISSING::failure);
        RegistrationPlan plan = RegistrationPlan.calculate(trade, rules);
        OrderApplyRecord record = OrderApplyRecord.registered(
                source, trade, rules, plan, payload, encode(plan.getMakeOutLineRefs()));
        OrderApplyRecord saved = this.orderApplyRecordService.createOrderApplyRecord(record, plan, rules);
        return new OrderApplyRecordVo(saved, OrderApplyRecordVo.Status.REGISTERED);
    }

    private OrderApplyRecord find(String source, RegistrationTrade trade) {
        return orders.findByBizSystemCodeAndTradeTypeCodeAndTradeFlowNo(source, trade.getTradeTypeCode(),
                trade.getTradeFlowNo()).orElse(null);
    }

    private static OrderApplyRecordVo replay(OrderApplyRecord existing, String source, RegistrationTrade trade,
                                                    String payload) {
        if (!source.equals(existing.getBizSystemCode()) || !trade.getTradeTypeCode().equals(existing.getTradeTypeCode())
                || !trade.getTradeFlowNo().equals(existing.getTradeFlowNo()) || !payload.equals(existing.getSourcePayload())) {
            throw OrderApplyErrorCode.TRADE_CONFLICT.failure();
        }
        return new OrderApplyRecordVo(existing, OrderApplyRecordVo.Status.ALREADY_REGISTERED);
    }

    private String canonicalPayload(RegistrationTrade trade) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("schemaVersion", 1);
        payload.put("ouCode", trade.getOuCode());
        payload.put("userRef", trade.getUserRef());
        payload.put("tradeTime", trade.getTradeTime().toString());
        payload.put("currencyCode", trade.getCurrencyCode());
        List<Map<String, String>> payments = new ArrayList<>();
        for (RegistrationTrade.Payment payment : trade.getPayments()) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("lineRef", payment.getLineRef());
            row.put("payTypeCode", payment.getPayTypeCode());
            row.put("goodsCode", payment.getGoodsCode());
            row.put("amount", payment.getAmount());
            payments.add(row);
        }
        payload.put("payments", payments);
        return encode(payload);
    }

    private String encode(Object value) {
        try {
            return json.writeValueAsString(value);
        } catch (JsonProcessingException failure) {
            throw OrderApplyErrorCode.PERSISTENCE_FAILED.failure(failure);
        }
    }
}
