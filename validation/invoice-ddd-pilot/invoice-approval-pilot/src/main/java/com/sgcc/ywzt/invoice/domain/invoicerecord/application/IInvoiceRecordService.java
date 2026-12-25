package com.sgcc.ywzt.invoice.domain.invoicerecord.application;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.model.ApprovalRequest;

public interface IInvoiceRecordService {

    void auditPass(InvoiceRecord invoiceRecord, ApprovalRequest request);

    void completeInvoice(InvoiceRecord invoiceRecord);

    void confirmRedInvoice(InvoiceRecord invoiceRecord);

    InvoiceRecord createFollowUpInvoice(InvoiceRecord original, String applyFlowNo, long reopenId);
}
