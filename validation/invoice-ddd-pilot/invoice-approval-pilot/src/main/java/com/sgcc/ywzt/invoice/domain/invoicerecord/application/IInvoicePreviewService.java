package com.sgcc.ywzt.invoice.domain.invoicerecord.application;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyInvoiceItem;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoicePreview;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoicePreviewVo;

import java.util.List;

public interface IInvoicePreviewService {

    InvoicePreviewVo createInvoicePreview(InvoicePreview preview, List<OrderApplyInvoiceItem> sourceItems);

    InvoicePreviewVo getInvoicePreview(InvoicePreview preview);
}
