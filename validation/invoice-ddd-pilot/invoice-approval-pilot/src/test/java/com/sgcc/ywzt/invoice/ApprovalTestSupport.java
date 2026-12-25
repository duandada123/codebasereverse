package com.sgcc.ywzt.invoice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sgcc.ywzt.invoice.domain.invoicerecord.AuditStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceType;
import com.sgcc.ywzt.invoice.domain.invoicerecord.domainservice.InvoiceAuditDomainService;
import com.sgcc.ywzt.invoice.domain.invoicerecord.dto.InvoiceAuditPassDto;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceAuditRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceAuditVo;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceAuditErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.mq.OutboxRepository;
import com.sinogale.common.constants.ValidStatus;
import com.sinogale.common.exception.BusinessException;
import org.junit.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public abstract class ApprovalTestSupport {
    @Autowired InvoiceAuditDomainService approvals;
    @Autowired InvoiceRecordRepository invoices;
    @Autowired InvoiceAuditRecordRepository decisions;
    @Autowired OutboxRepository outbox;
    @Autowired JdbcTemplate sql;
    @Autowired ObjectMapper json;
    @Autowired PilotTestConfiguration.TestAccessPolicy access;
    @Autowired PilotTestConfiguration.TestPublisher publisher;
    @Autowired PilotTestConfiguration.TestClock clock;

    @Before
    public void resetFixtures() {
        outbox.deleteAllInBatch();
        decisions.deleteAllInBatch();
        invoices.deleteAllInBatch();
        access.reset();
        access.authenticate();
        publisher.action = (id, payload) -> {};
        clock.reset();
    }

    InvoiceRecord pending(String flow) {
        return seed(flow, InvoiceType.SPECIAL_INVOICE, InvoiceStatus.WAITING,
                AuditStatus.UNDER_REVIEW);
    }

    InvoiceRecord seed(String flow, InvoiceType type, InvoiceStatus status, AuditStatus audit) {
        InvoiceRecord row = invoices.saveAndFlush(new InvoiceRecord(flow, 9001L, type, status,
                audit, ValidStatus.INVALID, 1));
        access.grant(row.getId());
        return row;
    }

    InvoiceAuditVo approve(InvoiceRecord invoice, String key) {
        return approvals.auditPass(new InvoiceAuditPassDto(invoice.getId(), 1, key));
    }

    static BusinessException assertFailure(InvoiceAuditErrorCode error, Runnable operation) {
        try {
            operation.run();
            fail("Expected " + error);
            return null;
        } catch (BusinessException failure) {
            assertEquals(error, failure.getMsg());
            return failure;
        }
    }

    void assertCounts(long decisionCount, long outboxCount) {
        assertEquals(decisionCount, decisions.count());
        assertEquals(outboxCount, outbox.count());
    }

    InvoiceRecord load(InvoiceRecord row) {
        return invoices.findById(row.getId()).get();
    }
}
