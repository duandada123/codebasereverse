package com.sgcc.ywzt.invoice.domain.invoicerecord.application;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.model.ApprovalRequest;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceRecordRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class InvoiceRecordServiceImpl implements IInvoiceRecordService {

    private final InvoiceRecordRepository invoiceRecordRepository;

    @Override
    public void auditPass(InvoiceRecord invoiceRecord, ApprovalRequest request) {
        invoiceRecord.auditPass(request);
        // 先刷新根实体的版本检查，再由 Repository 发布领域事件。
        this.invoiceRecordRepository.saveAndFlush(invoiceRecord);
    }

    @Override
    public void completeInvoice(InvoiceRecord invoiceRecord) {
        invoiceRecord.completeBlue();
        this.invoiceRecordRepository.saveAndFlush(invoiceRecord);
    }

    @Override
    public void confirmRedInvoice(InvoiceRecord invoiceRecord) {
        invoiceRecord.confirmRed();
        this.invoiceRecordRepository.saveAndFlush(invoiceRecord);
    }

    @Override
    public InvoiceRecord createFollowUpInvoice(InvoiceRecord original, String applyFlowNo, long reopenId) {
        return this.invoiceRecordRepository.saveAndFlush(original.createFollowUp(applyFlowNo, reopenId));
    }
}
