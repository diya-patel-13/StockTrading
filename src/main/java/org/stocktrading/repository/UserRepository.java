package org.stocktrading.repository;

import org.stocktrading.models.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UserRepository {
    private final Map<String, User> users = new HashMap<>();

    public User save(User user)
    {
        users.put(user.getUsername(),user);
        return  user;
    }

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    public boolean existsByUsername(String username)
    {
        return users.containsKey(username);
    }
}
