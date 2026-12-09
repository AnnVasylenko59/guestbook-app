package app.core.port;

import app.core.domain.UserAccount;
import java.util.Optional;

public interface UserRepositoryPort {
    Optional<UserAccount> findByUsername(String username);
    UserAccount save(UserAccount user);
}