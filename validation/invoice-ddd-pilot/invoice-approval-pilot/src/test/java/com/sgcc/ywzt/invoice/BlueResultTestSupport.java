package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.applyrecord.repository.OrderApplyRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.AuditStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceType;
import com.sgcc.ywzt.invoice.domain.invoicerecord.domainservice.InvoiceResultDomainService;
import com.sgcc.ywzt.invoice.domain.invoicerecord.dto.BlueInvoiceResultDto;
import com.sgcc.ywzt.invoice.domain.invoicerecord.model.InvoiceFaceDetails;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceChangeRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.BlueInvoiceResultVo;
import com.sgcc.ywzt.invoice.domain.request.InvoiceResultBinding;
import com.sgcc.ywzt.invoice.domain.request.repository.InvoiceResultBindingRepository;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import com.sinogale.common.exception.BusinessException;
import org.junit.Before;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public abstract class BlueResultTestSupport extends ApprovalTestSupport {
    static final String SCOPE = "test-channel:issuer-1";
    static final long GENERATION = 41;

    @Autowired InvoiceResultDomainService results;
    @Autowired InvoiceResultBindingRepository bindings;
    @Autowired OrderApplyRecordRepository orders;
    @Autowired InvoiceChangeRecordRepository facts;
    @Autowired PilotTestConfiguration.TestResultSourcePolicy resultSource;
    @Autowired PilotTestConfiguration.ResultReadBarriers resultReads;

    @Before
    public void resetResultFixtures() {
        facts.deleteAllInBatch();
        bindings.deleteAllInBatch();
        orders.deleteAllInBatch();
        resultSource.reset();
        resultSource.authenticate(SCOPE);
    }

    InvoiceRecord approved(String flow) {
        return seed(flow, InvoiceType.SPECIAL_INVOICE, InvoiceStatus.WAITING, AuditStatus.REVIEW_PASS);
    }

    OrderApplyRecord activeOrder(InvoiceRecord invoice) {
        return orders.saveAndFlush(new OrderApplyRecord(invoice.getId(), GENERATION));
    }

    InvoiceResultBinding bind(String request, InvoiceRecord invoice, OrderApplyRecord order, long generation,
                              boolean fullCoverage) {
        return bind(SCOPE, request, invoice, order, generation, fullCoverage);
    }

    InvoiceResultBinding bind(String scope, String request, InvoiceRecord invoice, OrderApplyRecord order,
                              long generation, boolean fullCoverage) {
        resultSource.grant(scope, request);
        return bindings.saveAndFlush(new InvoiceResultBinding(scope, request, invoice.getId(), order.getId(),
                generation, fullCoverage));
    }

    BlueInvoiceResultDto result(String request, String ticket) {
        return result(request, ticket, "000100", "60", "3.4", "delivery-1");
    }

    BlueInvoiceResultDto result(String request, String ticket, String number,
                                    String amount, String tax, String delivery) {
        return new BlueInvoiceResultDto(request, ticket,
                new InvoiceFaceDetails(number, "0098", LocalDate.of(2026, 11, 6), amount, tax), delivery);
    }

    void assertReview(BlueInvoiceResultVo.Reason reason, BlueInvoiceResultDto command) {
        BlueInvoiceResultVo outcome = results.handleInvoiceResult(command);
        assertEquals(BlueInvoiceResultVo.Status.REVIEW_REQUIRED, outcome.getStatus());
        assertEquals(reason, outcome.getReason());
    }

    static BusinessException assertResultError(InvoiceResultErrorCode expected, Runnable call) {
        try {
            call.run();
            fail("Expected " + expected);
            return null;
        } catch (BusinessException failure) {
            assertEquals(expected, failure.getMsg());
            return failure;
        }
    }

    OrderApplyRecord loadOrder(OrderApplyRecord order) {
        return orders.findById(order.getId()).get();
    }
}
