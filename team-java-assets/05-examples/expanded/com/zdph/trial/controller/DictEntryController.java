package com.zdph.trial.controller;

import com.bjzdph.common.model.OpenAPIResponse;
import com.bjzdph.common.model.PageRequestWrapper;
import com.zdph.trial.domain.dictentry.application.IDictEntryService;
import com.zdph.trial.domain.dictentry.query.DictEntryQuery;
import com.zdph.trial.domain.dictentry.vo.DictEntryVo;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("dictionary")
public class DictEntryController {
    private final IDictEntryService dictEntryService;

    public DictEntryController(IDictEntryService dictEntryService) {
        this.dictEntryService = dictEntryService;
    }

    @GetMapping("findById/{id}")
    public OpenAPIResponse<DictEntryVo> findById(@PathVariable("id") Long id) {
        return OpenAPIResponse.success(dictEntryService.findById(id));
    }

    @PostMapping("findByPage")
    public OpenAPIResponse<Page<DictEntryVo>> findByPage(@RequestBody PageRequestWrapper<DictEntryQuery> query) {
        return OpenAPIResponse.success(dictEntryService.findByPage(query));
    }
}
