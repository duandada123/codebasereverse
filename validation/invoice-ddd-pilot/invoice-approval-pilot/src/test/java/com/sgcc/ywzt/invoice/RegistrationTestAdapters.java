package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationRules;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationTrade;
import com.sgcc.ywzt.invoice.infrastructure.constants.OrderApplyErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.facade.OrderRegistrationAccessPolicy;
import com.sgcc.ywzt.invoice.infrastructure.facade.RegistrationRuleProvider;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

final class RegistrationTestAdapters {
    private RegistrationTestAdapters() {
    }

    static final class Access implements OrderRegistrationAccessPolicy {
        private final ThreadLocal<String> source = new ThreadLocal<>();
        private final Set<List<String>> grants = ConcurrentHashMap.newKeySet();

        void authenticate(String scope) { source.set(scope); }
        void clearIdentity() { source.remove(); }
        void grant(String scope, String type, String organization) {
            grants.add(Arrays.asList(scope, type, organization));
        }
        void reset() {
            clearIdentity();
            grants.clear();
        }

        @Override
        public String requireSource(String tradeTypeCode, String ouCode) {
            String scope = source.get();
            if (scope == null || !grants.contains(Arrays.asList(scope, tradeTypeCode, ouCode))) {
                throw OrderApplyErrorCode.SOURCE_FORBIDDEN.failure();
            }
            return scope;
        }
    }

    static final class Rules implements RegistrationRuleProvider {
        private final Map<List<String>, Supplier<RegistrationRules>> snapshots = new ConcurrentHashMap<>();
        final AtomicInteger calls = new AtomicInteger();

        void use(String scope, String type, String organization, Supplier<RegistrationRules> supplier) {
            snapshots.put(Arrays.asList(scope, type, organization), supplier);
        }

        void reset() {
            snapshots.clear();
            calls.set(0);
        }

        @Override
        public Optional<RegistrationRules> resolve(String bizSystemCode, RegistrationTrade trade) {
            calls.incrementAndGet();
            Supplier<RegistrationRules> snapshot = snapshots.get(Arrays.asList(bizSystemCode,
                    trade.getTradeTypeCode(), trade.getOuCode()));
            return snapshot == null ? Optional.empty() : Optional.of(snapshot.get());
        }
    }
}
