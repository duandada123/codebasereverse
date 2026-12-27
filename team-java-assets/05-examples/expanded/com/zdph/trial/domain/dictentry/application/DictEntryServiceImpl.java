package com.zdph.trial.domain.dictentry.application;

import com.bjzdph.common.constants.ErrorCode;
import com.bjzdph.common.exception.BusinessException;
import com.bjzdph.common.model.PageRequestWrapper;
import com.bjzdph.jpa.support.BaseJpaService;
import com.querydsl.core.types.Predicate;
import com.zdph.trial.domain.dictentry.QDictEntry;
import com.zdph.trial.domain.dictentry.query.DictEntryQuery;
import com.zdph.trial.domain.dictentry.repository.DictEntryRepository;
import com.zdph.trial.domain.dictentry.vo.DictEntryVo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DictEntryServiceImpl extends BaseJpaService implements IDictEntryService {
    private final DictEntryRepository dictEntryRepository;

    public DictEntryServiceImpl(DictEntryRepository dictEntryRepository) {
        this.dictEntryRepository = dictEntryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DictEntryVo findById(Long id) {
        return new DictEntryVo(dictEntryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FIND_ERROR)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DictEntryVo> findByPage(PageRequestWrapper<DictEntryQuery> query) {
        if (query == null || query.getPage() == null || query.getPage() < 1 || query.getPageSize() < 1) {
            throw new IllegalArgumentException("Invalid page or page size");
        }
        QDictEntry root = new QDictEntry("dictEntry");
        Predicate condition = query.getBean() == null || query.getBean().getDictKey() == null ? root.id.isNotNull() : root.dictKey.eq(query.getBean().getDictKey());
        PageRequest page = PageRequest.of(query.getPage() - 1, query.getPageSize(), Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return dictEntryRepository.findAll(condition, page).map(DictEntryVo::new);
    }
}
