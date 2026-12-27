package {{packageName}}.domain.{{objectPackage}}.application;

import {{frameworkPackage}}.common.constants.ErrorCode;
import {{frameworkPackage}}.common.exception.BusinessException;
import {{frameworkPackage}}.jpa.support.BaseJpaService;
import {{packageName}}.domain.{{objectPackage}}.repository.{{entity}}Repository;
import {{packageName}}.domain.{{objectPackage}}.vo.{{entity}}Vo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class {{entity}}ServiceImpl extends BaseJpaService implements I{{entity}}Service {
    private final {{entity}}Repository {{camelEntity}}Repository;

    public {{entity}}ServiceImpl({{entity}}Repository {{camelEntity}}Repository) {
        this.{{camelEntity}}Repository = {{camelEntity}}Repository;
    }

    @Override
    public {{entity}}Vo findById(Long id) {
        return new {{entity}}Vo({{camelEntity}}Repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FIND_ERROR)));
    }
}
