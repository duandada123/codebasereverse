package com.zdph.trial.domain.review;

import com.bjzdph.jpa.support.BaseJpaAggregate;
import java.math.BigDecimal;
import javax.persistence.*;
import lombok.Getter;

@Entity
@Getter
@Table(name = "review_line", uniqueConstraints =
        @UniqueConstraint(columnNames = {"review_id", "item_code"}))
public class ReviewLine extends BaseJpaAggregate {
    @Column(name = "review_id", nullable = false)
    private Long reviewId;

    @Column(name = "item_code", nullable = false)
    private String itemCode;

    @Column(precision = 16, scale = 2, nullable = false)
    private BigDecimal amount;

    protected ReviewLine() {}

    public ReviewLine(Long reviewId, String itemCode, BigDecimal amount) {
        this.reviewId = reviewId;
        this.itemCode = itemCode;
        this.amount = amount;
    }
}
