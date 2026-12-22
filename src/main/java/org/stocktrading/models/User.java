package org.stocktrading.models;

import java.util.UUID;

public class User {
    private final UUID userId;
    private String userName;
    private String password;

    public User(String userName,String password)
    {
        this.userId = UUID.randomUUID();
        this.userName = userName;
        this.password = password;
    }

    public UUID getUserId()
    {
        return userId;
    }
    public String getUsername()
    {
        return userName;
    }

    public String getPassword()
    {
        return password;
    }
}