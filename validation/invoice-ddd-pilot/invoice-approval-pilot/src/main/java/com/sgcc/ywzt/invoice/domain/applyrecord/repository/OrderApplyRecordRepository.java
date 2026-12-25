package com.sgcc.ywzt.invoice.domain.applyrecord.repository;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sinogale.jpa.support.BaseRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import javax.persistence.LockModeType;

public interface OrderApplyRecordRepository extends BaseRepository<OrderApplyRecord, Long> {
    Optional<OrderApplyRecord> findByBizSystemCodeAndTradeTypeCodeAndTradeFlowNo(
            String bizSystemCode, String tradeTypeCode, String tradeFlowNo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select registration from OrderApplyRecord registration where registration.id = :id")
    Optional<OrderApplyRecord> findForPreview(@Param("id") long id);
}
