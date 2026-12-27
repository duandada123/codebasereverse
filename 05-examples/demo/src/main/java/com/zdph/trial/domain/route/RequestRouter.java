package com.zdph.trial.domain.route;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public final class RequestRouter<T, R> {
    public interface Provider<T, R> {
        boolean supports(T request);
        R execute(T request);
    }

    private final List<Predicate<T>> checks;
    private final List<Provider<T, R>> providers;
    private final Function<T, Optional<R>> previousResult;

    public RequestRouter(List<Predicate<T>> checks, List<Provider<T, R>> providers,
                         Function<T, Optional<R>> previousResult) {
        this.checks = new ArrayList<>(checks);
        this.providers = new ArrayList<>(providers);
        this.previousResult = previousResult;
    }

    public R handle(T request) {
        for (Predicate<T> check : checks) {
            if (!check.test(request)) {
                throw new IllegalArgumentException("Request rejected");
            }
        }
        Optional<R> existing = previousResult.apply(request);
        if (existing.isPresent()) {
            return existing.get();
        }
        Provider<T, R> selected = null;
        for (Provider<T, R> provider : providers) {
            if (provider.supports(request)) {
                if (selected != null) {
                    throw new IllegalStateException("Ambiguous route");
                }
                selected = provider;
            }
        }
        if (selected == null) {
            throw new IllegalArgumentException("Unsupported route");
        }
        return selected.execute(request);
    }
}
