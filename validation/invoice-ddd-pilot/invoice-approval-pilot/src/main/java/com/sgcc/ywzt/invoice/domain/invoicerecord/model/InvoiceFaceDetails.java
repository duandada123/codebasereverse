package com.sgcc.ywzt.invoice.domain.invoicerecord.model;

import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Getter
@EqualsAndHashCode
@Embeddable
public class InvoiceFaceDetails {
    private static final Pattern DECIMAL = Pattern.compile("-?[0-9]+(\\.[0-9]+)?");

    @Column(name = "invoice_no", nullable = false, length = 128)
    private String invoiceNo;
    @Column(name = "invoice_code", length = 128)
    private String invoiceCode;
    @Column(name = "issued_on", nullable = false)
    private LocalDate issuedOn;
    @Column(name = "total_amount", nullable = false, length = 128)
    private String totalAmount;
    @Column(name = "tax_amount", nullable = false, length = 128)
    private String taxAmount;

    protected InvoiceFaceDetails() {
    }

    public InvoiceFaceDetails(String invoiceNo, String invoiceCode, LocalDate issuedOn,
                              String totalAmount, String taxAmount) {
        this.invoiceNo = requireIdentifier(invoiceNo);
        this.invoiceCode = invoiceCode == null ? null : requireIdentifier(invoiceCode);
        if (issuedOn == null) {
            throw InvoiceResultErrorCode.INVALID_INPUT.failure();
        }
        this.issuedOn = issuedOn;
        this.totalAmount = normalizeDecimal(totalAmount);
        this.taxAmount = normalizeDecimal(taxAmount);
    }

    public static String requireIdentifier(String value) {
        if (value == null || value.isEmpty() || value.length() > 128 || !value.equals(value.trim())) {
            throw InvoiceResultErrorCode.INVALID_INPUT.failure();
        }
        return value;
    }

    private static String normalizeDecimal(String value) {
        if (value == null || value.length() > 128 || !DECIMAL.matcher(value).matches()) {
            throw InvoiceResultErrorCode.INVALID_INPUT.failure();
        }
        return new BigDecimal(value).stripTrailingZeros().toPlainString();
    }
}
