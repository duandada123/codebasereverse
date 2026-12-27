package {{packageName}};

import static org.junit.Assert.assertNotNull;

import com.querydsl.jpa.impl.JPAQueryFactory;
import javax.persistence.EntityManagerFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest
public class {{application}}Test {
  @Autowired private JPAQueryFactory queryFactory;
  @Autowired private EntityManagerFactory entityManagerFactory;

  @Test
  public void loadsJpaAndQueryDsl() {
    assertNotNull(queryFactory);
    assertNotNull(entityManagerFactory.getMetamodel());
  }
}
