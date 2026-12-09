package app.persistence.adapter;

import app.core.domain.UserAccount;
import app.core.port.UserRepositoryPort;
import app.persistence.entity.UserEntity;
import app.persistence.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class JpaUserAdapter implements UserRepositoryPort {

    private final UserRepository userRepository;

    public JpaUserAdapter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return userRepository.findByUsername(username).map(this::toDomain);
    }

    @Override
    public UserAccount save(UserAccount user) {
        UserEntity entity = new UserEntity();
        entity.setId(user.getId());
        entity.setUsername(user.getUsername());
        entity.setPassword(user.getPasswordHash());
        entity.setRole(user.getRole());

        UserEntity saved = userRepository.save(entity);
        return toDomain(saved);
    }

    private UserAccount toDomain(UserEntity entity) {
        return new UserAccount(
                entity.getId(),
                entity.getUsername(),
                entity.getPassword(),
                entity.getRole()
        );
    }
}