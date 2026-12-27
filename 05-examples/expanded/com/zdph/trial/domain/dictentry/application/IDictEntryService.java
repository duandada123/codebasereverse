package com.zdph.trial.domain.dictentry.application;

import com.bjzdph.common.model.PageRequestWrapper;
import com.zdph.trial.domain.dictentry.query.DictEntryQuery;
import com.zdph.trial.domain.dictentry.vo.DictEntryVo;
import org.springframework.data.domain.Page;

public interface IDictEntryService {
    DictEntryVo findById(Long id);

    Page<DictEntryVo> findByPage(PageRequestWrapper<DictEntryQuery> query);
}
