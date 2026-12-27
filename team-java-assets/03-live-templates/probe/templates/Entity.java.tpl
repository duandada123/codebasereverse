package {{packageName}}.domain.{{objectPackage}};

import {{frameworkPackage}}.codegen.dto.GenDto;
import {{frameworkPackage}}.codegen.mapper.GenMapper;
import {{frameworkPackage}}.codegen.query.GenQuery;
import {{frameworkPackage}}.codegen.query.QueryItem;
import {{frameworkPackage}}.codegen.updater.GenUpdater;
import {{frameworkPackage}}.codegen.vo.GenVo;
import {{frameworkPackage}}.jpa.support.BaseJpaAggregate;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "{{tableName}}")
@Data
@GenDto(pkgName = "{{packageName}}.domain.{{objectPackage}}.dto")
@GenVo(pkgName = "{{packageName}}.domain.{{objectPackage}}.vo")
@GenMapper(pkgName = "{{packageName}}.domain.{{objectPackage}}.mapper")
@GenUpdater(pkgName = "{{packageName}}.domain.{{objectPackage}}.updater")
@GenQuery(pkgName = "{{packageName}}.domain.{{objectPackage}}.query")
public class {{entity}} extends BaseJpaAggregate {
    @QueryItem
    @Column(name = "label", nullable = false)
    private String label;
}
