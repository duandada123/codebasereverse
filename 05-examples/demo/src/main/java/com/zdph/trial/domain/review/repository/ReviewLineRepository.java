package com.zdph.trial.domain.review.repository;

import com.bjzdph.jpa.support.BaseRepository;
import com.zdph.trial.domain.review.ReviewLine;

public interface ReviewLineRepository extends BaseRepository<ReviewLine, Long> {
    java.util.List<ReviewLine> findAllByReviewId(Long reviewId);
}
