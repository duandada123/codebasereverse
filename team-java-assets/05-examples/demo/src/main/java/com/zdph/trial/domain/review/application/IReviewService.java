package com.zdph.trial.domain.review.application;

import com.zdph.trial.domain.review.Review;
import java.math.BigDecimal;
import java.util.List;
import lombok.Value;

public interface IReviewService {
    @Value
    class Line {
        String code;
        BigDecimal amount;
    }

    Long submit(List<Line> items);
    void decide(Long id, Review.State next);
}
