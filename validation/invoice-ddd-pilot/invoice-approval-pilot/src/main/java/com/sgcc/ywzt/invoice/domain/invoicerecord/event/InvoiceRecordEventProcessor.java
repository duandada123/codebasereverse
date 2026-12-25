package com.sgcc.ywzt.invoice.domain.invoicerecord.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceAuditRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.model.ApprovalRequest;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceAuditRecordRepository;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceAuditErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.mq.OutboxMessage;
import com.sgcc.ywzt.invoice.infrastructure.mq.OutboxRepository;
import lombok.AllArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@AllArgsConstructor
public class InvoiceRecordEventProcessor {

    private final InvoiceAuditRecordRepository invoiceAuditRecordRepository;

    private final OutboxRepository outboxRepository;

    private final ObjectMapper objectMapper;

    private final Clock clock;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void onApproval(InvoiceApprovedEvent event) {
        ApprovalRequest request = event.getRequest();
        this.invoiceAuditRecordRepository.save(new InvoiceAuditRecord(event));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("schemaVersion", 1);
        payload.put("eventId", event.getOperationId());
        payload.put("invoiceId", request.getInvoiceId());
        payload.put("applyFlowNo", event.getApplyFlowNo());
        payload.put("reviewRound", request.getReviewRound());

        try {
            this.outboxRepository.save(new OutboxMessage(event.getOperationId(), request.getInvoiceId(),
                    request.getReviewRound(), this.objectMapper.writeValueAsString(payload), this.clock.instant()));
        } catch (JsonProcessingException failure) {
            throw InvoiceAuditErrorCode.PERSISTENCE_FAILED.failure(failure);
        }
    }
}
