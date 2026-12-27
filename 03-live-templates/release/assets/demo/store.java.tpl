package {{packageName}};

import java.util.Optional;

public interface {{entity}}Store {
    Optional<{{entity}}> findById(long id);
}
