package com.zdph.trial.domain.review;

import lombok.Value;

@Value
public class ReviewDecided {
    Long reviewId;
    Review.State state;
}
