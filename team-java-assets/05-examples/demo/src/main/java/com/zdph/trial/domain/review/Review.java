package com.zdph.trial.domain.review;

import com.bjzdph.jpa.support.BaseJpaAggregate;
import com.zdph.trial.domain.review.event.ReviewDecided;
import java.math.BigDecimal;
import javax.persistence.*;
import lombok.Getter;

@Entity
@Getter
@Table(name = "review_header")
public class Review extends BaseJpaAggregate {
    public enum State { PENDING, APPROVED, REJECTED }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private State state = State.PENDING;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal total;

    protected Review() {}

    public Review(BigDecimal total) {
        this.total = total;
    }

    public void decide(State next) {
        if (state != State.PENDING || (next != State.APPROVED && next != State.REJECTED)) {
            throw new IllegalStateException("Only a pending review can be decided");
        }
        state = next;
        registerEvent(new ReviewDecided(getId(), state));
    }
}
