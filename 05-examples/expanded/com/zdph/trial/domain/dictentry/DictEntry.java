package com.zdph.trial.domain.dictentry;

import com.bjzdph.codegen.query.GenQuery;
import com.bjzdph.codegen.vo.GenVo;
import com.bjzdph.jpa.support.BaseJpaAggregate;
import javax.persistence.Entity;
import javax.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "dict_entry")
@Data
@GenVo(pkgName = "com.zdph.trial.domain.dictentry.vo")
@GenQuery(pkgName = "com.zdph.trial.domain.dictentry.query")
public class DictEntry extends BaseJpaAggregate {
    @com.bjzdph.codegen.query.QueryItem
    @javax.persistence.Column(nullable = false)
    private String dictKey;

    @javax.persistence.Column(nullable = false)
    private String dictValue;
}
