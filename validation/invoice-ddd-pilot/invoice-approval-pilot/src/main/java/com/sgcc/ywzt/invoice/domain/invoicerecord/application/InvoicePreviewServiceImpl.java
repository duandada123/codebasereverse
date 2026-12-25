package com.sgcc.ywzt.invoice.domain.invoicerecord.application;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyInvoiceItem;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoicePreview;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoicePreviewItem;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoicePreviewItemRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoicePreviewRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoicePreviewVo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class InvoicePreviewServiceImpl implements IInvoicePreviewService {

    private final InvoicePreviewRepository invoicePreviewRepository;

    private final InvoicePreviewItemRepository invoicePreviewItemRepository;

    @Override
    public InvoicePreviewVo createInvoicePreview(InvoicePreview preview, List<OrderApplyInvoiceItem> sourceItems) {
        InvoicePreview saved = this.invoicePreviewRepository.saveAndFlush(preview);
        List<InvoicePreviewItem> items = sourceItems.stream()
                .map(item -> new InvoicePreviewItem(saved.getId(), item))
                .collect(Collectors.toList());
        List<InvoicePreviewItem> savedItems = this.invoicePreviewItemRepository.saveAll(items);
        this.invoicePreviewItemRepository.flush();
        return new InvoicePreviewVo(saved, savedItems);
    }

    @Override
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public InvoicePreviewVo getInvoicePreview(InvoicePreview preview) {
        return new InvoicePreviewVo(preview,
                this.invoicePreviewItemRepository.findByPreviewIdOrderByGoodsCode(preview.getId()));
    }
}
