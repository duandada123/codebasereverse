package com.sgcc.ywzt.invoice.infrastructure.facade;

import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationRules;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationTrade;

import java.util.Optional;

public interface RegistrationRuleProvider {
    // Resolve the seller and the rules for this authorized, normalized trade.
    Optional<RegistrationRules> resolve(String bizSystemCode, RegistrationTrade trade);
}
