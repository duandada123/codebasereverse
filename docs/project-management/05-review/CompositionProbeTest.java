package com.zdph.trial;

import com.zdph.trial.domain.review.Review;
import com.zdph.trial.domain.review.ReviewLine;
import com.zdph.trial.domain.review.application.IReviewService;
import com.zdph.trial.domain.review.application.IReviewService.Line;
import com.zdph.trial.domain.review.event.ReviewDecided;
import com.zdph.trial.domain.review.repository.ReviewLineRepository;
import com.zdph.trial.domain.review.repository.ReviewRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.springframework.test.context.junit4.SpringRunner;
import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import(CompositionProbeTest.Watcher.class)
public class CompositionProbeTest {
    @TestConfiguration
    public static class Watcher {
        private final List<ReviewDecided> seen = new ArrayList<>();

        @EventListener
        public void record(ReviewDecided event) {
            seen.add(event);
        }
    }

    @Autowired private Watcher watcher;
    @Autowired private IReviewService service;
    @Autowired private ReviewRepository headers;
    @Autowired private ReviewLineRepository lines;

    private Long submit() {
        return service.submit(Arrays.asList(new Line("A", new BigDecimal("1.10")),
                new Line("A", new BigDecimal("0.20")), new Line("B", new BigDecimal("2.00"))));
    }

    private void checkDocument(Long id, Review.State state) {
        Review header = headers.findById(id).get();
        assertEquals(state, header.getState());
        assertEquals(new BigDecimal("3.30"), header.getTotal());
        List<ReviewLine> items = lines.findAllByReviewId(id);
        assertEquals(2, items.size());
        assertTrue(items.stream().anyMatch(line -> "A".equals(line.getItemCode())
                && new BigDecimal("1.30").equals(line.getAmount())));
        assertTrue(items.stream().anyMatch(line -> "B".equals(line.getItemCode())
                && new BigDecimal("2.00").equals(line.getAmount())));
    }

    @Test
    public void submitThenDecideOnlyOneHeader() {
        int before = watcher.seen.size();
        Long id = submit();
        Long other = submit();
        assertNotEquals(id, other);
        checkDocument(id, Review.State.PENDING);
        checkDocument(other, Review.State.PENDING);
        assertEquals(before, watcher.seen.size());

        service.decide(id, Review.State.APPROVED);
        checkDocument(id, Review.State.APPROVED);
        checkDocument(other, Review.State.PENDING);
        assertEquals(before + 1, watcher.seen.size());
        assertEquals(new ReviewDecided(id, Review.State.APPROVED), watcher.seen.get(before));
    }

    @Test
    public void previousDecisionCannotBeOverwritten() {
        for (Review.State first : Arrays.asList(Review.State.APPROVED, Review.State.REJECTED)) {
            Long id = submit();
            int before = watcher.seen.size();
            service.decide(id, first);
            for (Review.State next : Review.State.values()) {
                try {
                    service.decide(id, next);
                    fail("A completed decision was overwritten");
                } catch (IllegalStateException expected) {
                    checkDocument(id, first);
                    assertEquals(before + 1, watcher.seen.size());
                    assertEquals(new ReviewDecided(id, first), watcher.seen.get(before));
                }
            }
        }
    }

    @Test
    public void invalidDecisionPreservesSubmissionThenReject() {
        int before = watcher.seen.size();
        Long id = submit();
        for (Review.State target : new Review.State[]{null, Review.State.PENDING}) {
            try {
                service.decide(id, target);
                fail("Invalid target accepted");
            } catch (IllegalStateException expected) {
                checkDocument(id, Review.State.PENDING);
            }
            assertEquals(before, watcher.seen.size());
        }

        service.decide(id, Review.State.REJECTED);
        checkDocument(id, Review.State.REJECTED);
        assertEquals(before + 1, watcher.seen.size());
        assertEquals(new ReviewDecided(id, Review.State.REJECTED), watcher.seen.get(before));
    }
}
