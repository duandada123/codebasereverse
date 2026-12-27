package com.zdph.trial.domain.review.application;

import com.zdph.trial.domain.review.Review;
import com.zdph.trial.domain.review.ReviewLine;
import com.zdph.trial.domain.review.repository.ReviewLineRepository;
import com.zdph.trial.domain.review.repository.ReviewRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReviewServiceImpl implements IReviewService {
    private final ReviewRepository reviews;
    private final ReviewLineRepository lines;

    public ReviewServiceImpl(ReviewRepository reviews, ReviewLineRepository lines) {
        this.reviews = reviews;
        this.lines = lines;
    }

    @Override
    public Long submit(List<Line> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("At least one line required");
        }
        Map<String, BigDecimal> amounts = new LinkedHashMap<>();
        for (Line line : items) {
            if (line == null || line.getCode() == null || line.getCode().trim().isEmpty()
                    || line.getAmount() == null || line.getAmount().signum() <= 0) {
                throw new IllegalArgumentException("Code and positive amount required");
            }
            amounts.merge(line.getCode(), line.getAmount().setScale(2, RoundingMode.UNNECESSARY),
                    BigDecimal::add);
        }
        BigDecimal total = amounts.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        Long id = reviews.saveAndFlush(new Review(total)).getId();
        amounts.forEach((code, amount) -> lines.save(new ReviewLine(id, code, amount)));
        lines.flush();
        return id;
    }

    @Override
    public void decide(Long id, Review.State next) {
        Review review = reviews.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Review not found"));
        review.decide(next);
        reviews.save(review);
    }
}
