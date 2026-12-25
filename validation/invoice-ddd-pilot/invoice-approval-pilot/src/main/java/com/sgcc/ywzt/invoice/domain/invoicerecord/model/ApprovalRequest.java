package com.sgcc.ywzt.invoice.domain.invoicerecord.model;

import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceAuditErrorCode;
import lombok.Getter;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Getter
public final class ApprovalRequest {
    public static final String ACTION = "APPROVE_INVOICE";
    private final long invoiceId;
    private final long reviewRound;
    private final String requestKey;
    private final String actorId;
    private final String scopeHash;
    private final String payloadDigest;

    public ApprovalRequest(long invoiceId, long reviewRound, String requestKey, String actorId) {
        if (!usable(actorId)) {
            throw InvoiceAuditErrorCode.FORBIDDEN.failure();
        }
        if (invoiceId <= 0 || reviewRound <= 0 || !usable(requestKey)) {
            throw InvoiceAuditErrorCode.INVALID_INPUT.failure();
        }
        this.invoiceId = invoiceId;
        this.reviewRound = reviewRound;
        this.requestKey = requestKey;
        this.actorId = actorId;
        this.scopeHash = sha256("v1:" + ACTION + ":" + actorId.length() + ":" + actorId + ":" + requestKey);
        this.payloadDigest = sha256("v1:" + invoiceId + ":" + reviewRound);
    }

    private static boolean usable(String value) {
        return value != null && !value.trim().isEmpty() && value.length() <= 128;
    }

    private static String sha256(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(64);
            for (byte b : bytes) {
                result.append(Character.forDigit((b & 0xff) >>> 4, 16));
                result.append(Character.forDigit(b & 0xf, 16));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
