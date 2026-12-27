package {{packageName}}.controller;

import {{frameworkPackage}}.common.model.OpenAPIResponse;
import {{packageName}}.domain.{{objectPackage}}.application.I{{entity}}Service;
import {{packageName}}.domain.{{objectPackage}}.vo.{{entity}}Vo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("{{route}}")
public class {{entity}}Controller {
    private final I{{entity}}Service {{camelEntity}}Service;

    public {{entity}}Controller(I{{entity}}Service {{camelEntity}}Service) {
        this.{{camelEntity}}Service = {{camelEntity}}Service;
    }

    @GetMapping("findById/{id}")
    public OpenAPIResponse<{{entity}}Vo> findById(@PathVariable("id") Long id) {
        return OpenAPIResponse.success({{camelEntity}}Service.findById(id));
    }
}
