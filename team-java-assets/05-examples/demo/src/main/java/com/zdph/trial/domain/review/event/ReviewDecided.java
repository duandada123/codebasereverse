package com.zdph.trial.domain.review.event;

import com.zdph.trial.domain.review.Review;
import lombok.Value;

@Value
public class ReviewDecided {
    Long reviewId;
    Review.State state;
}
