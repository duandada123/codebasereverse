package {{packageName}}.domain.{{objectPackage}}.application;

import {{packageName}}.domain.{{objectPackage}}.vo.{{entity}}Vo;

public interface I{{entity}}Service {
    {{entity}}Vo findById(Long id);
}
