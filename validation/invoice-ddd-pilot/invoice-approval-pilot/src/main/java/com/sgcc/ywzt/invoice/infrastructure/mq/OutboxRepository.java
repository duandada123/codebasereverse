package com.sgcc.ywzt.invoice.infrastructure.mq;

import com.sinogale.jpa.support.BaseRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OutboxRepository extends BaseRepository<OutboxMessage, Long> {
    Optional<OutboxMessage> findByEventId(String eventId);

    @Query("select m from OutboxMessage m where "
            + "(m.deliveryState = :pending and m.nextAttemptAt <= :now) or "
            + "(m.deliveryState = :sending and m.leaseUntil <= :now) order by m.id")
    List<OutboxMessage> findDue(@Param("pending") OutboxMessage.State pending,
                               @Param("sending") OutboxMessage.State sending,
                               @Param("now") Instant now, Pageable page);
}
