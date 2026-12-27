package com.zdph.trial;

import com.zdph.trial.domain.route.RequestRouter;
import com.zdph.trial.domain.route.RequestRouter.Provider;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class RoutingTest {
    private int writes;
    private final Provider<String, String> provider = new Provider<String, String>() {
        public boolean supports(String key) { return key.startsWith("A"); }
        public String execute(String key) { writes++; return "new"; }
    };
    private final RequestRouter<String,String> router = new RequestRouter<>(
            Arrays.asList(key -> key != null, key -> !key.isEmpty()),
            Collections.singletonList(provider),
            key -> "A1".equals(key) ? Optional.of("cached") : Optional.empty());

    @Test public void replaySkipsExecution() {
        assertEquals("cached", router.handle("A1"));
        assertEquals(0, writes);
    }

    @Test public void onlyMatchedProviderExecutes() {
        assertEquals("new", router.handle("A2"));
        assertEquals(1, writes);
    }

    @Test public void invalidOrUnsupportedStops() {
        for (String key : Arrays.asList(null, "", "B1")) {
            try {
                router.handle(key);
                fail("Expected rejection");
            } catch (IllegalArgumentException expected) {
                assertEquals(0, writes);
            }
        }
    }

    @Test public void ambiguousRouteStops() {
        RequestRouter<String,String> duplicate = new RequestRouter<>(Collections.emptyList(),
                Arrays.asList(provider, provider), key -> Optional.empty());
        try {
            duplicate.handle("A2");
            fail("Ambiguous routing must fail");
        } catch (IllegalStateException expected) {
            assertEquals(0, writes);
        }
    }
}
