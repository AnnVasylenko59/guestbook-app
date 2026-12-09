package app.core.service;

import app.core.domain.UserAccount;
import app.core.port.UserRepositoryPort;

import java.util.Optional;

public class UserService {

    private final UserRepositoryPort userRepositoryPort;

    public UserService(UserRepositoryPort userRepositoryPort) {
        this.userRepositoryPort = userRepositoryPort;
    }

    public Optional<UserAccount> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        return userRepositoryPort.findByUsername(username.trim());
    }

    public UserAccount registerUser(String username, String passwordHash, String role) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        String cleanRole = (role == null || role.isBlank()) ? "USER" : role.trim();
        UserAccount account = new UserAccount(null, username.trim(), passwordHash, cleanRole);
        return userRepositoryPort.save(account);
    }
}