package com.zdph.trial;

import com.zdph.trial.domain.dictentry.DictEntry;
import com.zdph.trial.domain.dictentry.repository.DictEntryRepository;
import com.zdph.trial.domain.review.Review;
import com.zdph.trial.domain.review.application.IReviewService;
import com.zdph.trial.domain.review.application.IReviewService.Line;
import com.zdph.trial.domain.review.event.ReviewDecided;
import com.zdph.trial.domain.review.repository.ReviewLineRepository;
import com.zdph.trial.domain.review.repository.ReviewRepository;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.Assert.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RunWith(SpringRunner.class)
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureMockMvc
@Import(ExampleTest.Observer.class)
public class ExampleTest {
    @TestConfiguration
    public static class Observer {
        private final java.util.List<ReviewDecided> events = new java.util.ArrayList<>();

        @EventListener
        public void record(ReviewDecided event) {
            events.add(event);
        }
    }

    @Autowired private Observer observer;
    @Autowired private IReviewService service;
    @Autowired private ReviewRepository reviews;
    @Autowired private ReviewLineRepository lines;
    @Autowired private DictEntryRepository entries;
    @Autowired private MockMvc mvc;

    @Test
    public void filterPageAndExcludeWrites() throws Exception {
        for (String key : Arrays.asList("A", "A", "B")) {
            DictEntry entry = new DictEntry();
            entry.setDictKey(key);
            entry.setDictValue("value");
            entries.saveAndFlush(entry);
        }
        mvc.perform(post("/dictionary/findByPage").contentType("application/json")
                .content("{\"page\":1,\"pageSize\":1,\"bean\":{\"dictKey\":\"A\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.totalElements").value(2))
                .andExpect(jsonPath("$.result.content.length()").value(1))
                .andExpect(jsonPath("$.result.content[0].dictKey").value("A"));
        mvc.perform(post("/dictionary/create")).andExpect(status().isNotFound());
    }

    private Long submit() {
        return service.submit(Arrays.asList(new Line("A", new BigDecimal("1.10")),
                new Line("A", new BigDecimal("0.20")), new Line("B", new BigDecimal("2.00"))));
    }

    @Test
    public void mergeLinesAndCheckTotal() {
        Long id = submit();
        assertEquals(new BigDecimal("3.30"), reviews.findById(id).get().getTotal());
        assertEquals(2, lines.findAllByReviewId(id).size());
        assertTrue(lines.findAllByReviewId(id).stream().anyMatch(line ->
                line.getItemCode().equals("A") && line.getAmount().equals(new BigDecimal("1.30"))));
    }

    @Test
    public void failedSecondLineRollsBackHeaderAndFirstLine() {
        long headers = reviews.count();
        long details = lines.count();
        String tooLong = String.join("", Collections.nCopies(300, "x"));
        try {
            service.submit(Arrays.asList(new Line("A", BigDecimal.ONE),
                    new Line(tooLong, BigDecimal.ONE)));
            fail("Expected column length violation");
        } catch (org.springframework.dao.DataIntegrityViolationException expected) {
            assertEquals(headers, reviews.count());
            assertEquals(details, lines.count());
        }
    }

    @Test
    public void approveOnlyOnce() {
        Long id = submit();
        int before = observer.events.size();
        service.decide(id, Review.State.APPROVED);
        try {
            service.decide(id, Review.State.APPROVED);
            fail("Repeated approval must fail");
        } catch (IllegalStateException expected) {
            assertEquals(Review.State.APPROVED, reviews.findById(id).get().getState());
            assertEquals(before + 1, observer.events.size());
            assertEquals(new ReviewDecided(id, Review.State.APPROVED), observer.events.get(before));
        }
    }

    @Test
    public void cannotApproveRejected() {
        Long id = submit();
        service.decide(id, Review.State.REJECTED);
        int afterReject = observer.events.size();
        try {
            service.decide(id, Review.State.APPROVED);
            fail("Rejected review is final");
        } catch (IllegalStateException expected) {
            assertEquals(Review.State.REJECTED, reviews.findById(id).get().getState());
            assertEquals(afterReject, observer.events.size());
        }
    }
}
