package org.stocktrading.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {
    private final UUID userId;
    private String userName;
    private String password;
    private BigDecimal availableFunds;
    private final List<Holding> holdings;

    public User(String userName,String password)
    {
        this.userId = UUID.randomUUID();
        this.userName = userName;
        this.password = password;
        this.availableFunds = BigDecimal.ZERO;
        this.holdings = new ArrayList<>();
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
    public BigDecimal getAvailableFunds() {
        return availableFunds;
    }

    public void setAvailableFunds(BigDecimal availableFunds) {
        this.availableFunds = availableFunds;
    }

    public List<Holding> getHoldings() {
        return holdings;
    }
}