package {{packageName}};

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EntityScan(basePackages = "{{packageName}}.domain")
@EnableJpaRepositories(basePackages = "{{packageName}}.domain")
@SpringBootApplication
public class {{application}} {
  public static void main(String[] args) {
    SpringApplication.run({{application}}.class, args);
  }
}
