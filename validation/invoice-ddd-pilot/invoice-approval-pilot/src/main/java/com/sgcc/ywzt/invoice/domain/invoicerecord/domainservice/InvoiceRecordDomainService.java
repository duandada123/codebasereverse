package com.sgcc.ywzt.invoice.domain.invoicerecord.domainservice;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyInvoiceItem;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.applyrecord.repository.OrderApplyInvoiceItemRepository;
import com.sgcc.ywzt.invoice.domain.applyrecord.repository.OrderApplyRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoicePreview;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceType;
import com.sgcc.ywzt.invoice.domain.invoicerecord.application.IInvoicePreviewService;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoicePreviewRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoicePreviewVo;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoicePreviewErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.facade.InvoicePreviewAccessPolicy;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class InvoiceRecordDomainService {
    private final OrderApplyRecordRepository registrations;
    private final OrderApplyInvoiceItemRepository registrationItems;
    private final InvoicePreviewRepository previews;
    private final IInvoicePreviewService invoicePreviewService;
    private final InvoicePreviewAccessPolicy access;

    @Transactional
    public InvoicePreviewVo previewInvoice(long registrationId, InvoiceType invoiceType, String buyerName) {
        if (registrationId <= 0 || invoiceType != InvoiceType.ELECTRONIC_INVOICE
                || buyerName == null || buyerName.trim().isEmpty()
                || buyerName.length() > InvoicePreview.BUYER_NAME_LIMIT) {
            throw InvoicePreviewErrorCode.INVALID_INPUT.failure();
        }
        access.requireCreate(registrationId);
        OrderApplyRecord registration = registrations.findForPreview(registrationId)
                .orElseThrow(InvoicePreviewErrorCode.NOT_ACCESSIBLE::failure);
        if (!registration.canPreview()) {
            throw InvoicePreviewErrorCode.REGISTRATION_INELIGIBLE.failure();
        }
        List<OrderApplyInvoiceItem> sourceItems = registrationItems.findByOrderApplyRecordIdOrderByGoodsCode(registrationId);
        InvoicePreview preview = new InvoicePreview(registration, invoiceType, buyerName, sourceItems);
        try {
            return this.invoicePreviewService.createInvoicePreview(preview, sourceItems);
        } catch (DataAccessException failure) {
            throw InvoicePreviewErrorCode.PERSISTENCE_FAILED.failure(failure);
        }
    }

    @Transactional(readOnly = true)
    public InvoicePreviewVo getPreviewInvoice(long previewId) {
        InvoicePreview preview = previews.findById(previewId).orElseThrow(InvoicePreviewErrorCode.NOT_ACCESSIBLE::failure);
        access.requireRead(previewId, preview.getRegistrationId());
        return this.invoicePreviewService.getInvoicePreview(preview);
    }
}
