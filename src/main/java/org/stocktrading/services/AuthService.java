package org.stocktrading.services;

import org.stocktrading.models.User;
import org.stocktrading.repository.UserRepository;
import org.stocktrading.session.SessionManager;

import java.util.Optional;

public class AuthService {
    private final UserRepository userRepository;
    private final SessionManager sessionManager;

    public AuthService(UserRepository userRepository,SessionManager sessionManager)
    {
        this.userRepository = userRepository;
        this.sessionManager = sessionManager;
    }

    public boolean register(String username,String password)
    {
        if(username == null|| username.isEmpty()|| password == null || password.isEmpty())
        {
            return false;
        }

        username = username.trim();
        if(userRepository.existsByUsername(username))
        {
            return false;
        }

        User user = new User(username,password);
        userRepository.save(user);

        return true;
    }

    public boolean login(String username,String password)
    {
        if(username == null|| username.isEmpty()|| password == null || password.isEmpty())
        {
            return false;
        }

        Optional<User> user = userRepository.findByUsername(username.trim());

        if(user.isPresent() && user.get().getPassword().equals(password))
        {
            sessionManager.startSession(user.get());
            return true;
        }
        return false;
    }

    public void logout()
    {
        sessionManager.endSession();
    }
}
