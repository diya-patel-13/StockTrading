package org.stocktrading.services;

import org.stocktrading.models.Holding;
import org.stocktrading.models.User;
import org.stocktrading.repository.HoldingRepository;
import org.stocktrading.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;

public class UserService {
    private final UserRepository userRepository;
    private final HoldingRepository holdingRepository;

    public UserService(UserRepository userRepository,HoldingRepository holdingRepository)
    {
        this.userRepository = userRepository;
        this.holdingRepository = holdingRepository;
    }

    public boolean addFunds(User user, BigDecimal amount)
    {
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 ||
                amount.stripTrailingZeros().scale() > 2)
        {
            return false;
        }
        BigDecimal updatedFunds = user.getAvailableFunds().add(amount);
        user.setAvailableFunds(updatedFunds);
        userRepository.save(user);

        return true;
    }

    public boolean deductFunds(User user,BigDecimal amount)
    {
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 ||
                amount.stripTrailingZeros().scale() > 2)
        {
            return false;
        }

        if(user.getAvailableFunds().compareTo(amount) < 0)
        {
            return false;
        }

        BigDecimal updateFunds = user.getAvailableFunds().subtract(amount);
        user.setAvailableFunds(updateFunds);
        userRepository.save(user);

        return true;
    }

    public BigDecimal getAvailableFunds(User user) {
        return user.getAvailableFunds();
    }

    public List<Holding> getHoldings(User user) {
        return holdingRepository.findAllByUser(user);
    }
}
