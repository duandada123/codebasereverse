package com.sgcc.ywzt.invoice.domain.applyrecord.application;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationPlan;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationRules;

public interface IOrderApplyRecordService {

    OrderApplyRecord createOrderApplyRecord(OrderApplyRecord record, RegistrationPlan plan, RegistrationRules rules);
}
