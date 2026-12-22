package org.stocktrading.repository;

import org.stocktrading.models.Holding;
import org.stocktrading.models.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HoldingRepository {
    public Holding save(User user,Holding holding)
    {
        user.getHoldings().add(holding);
        return holding;
    }

    public Optional<Holding> findByStockSymbol(User user,String stockSymbol)
    {
        for(Holding holding : user.getHoldings())
        {
            if(holding.getStockSymbol().equalsIgnoreCase(stockSymbol))
            {
                return Optional.of(holding);
            }
        }
        return Optional.empty();
    }
    public List<Holding> findAllByUser(User user) {
        return new ArrayList<>(user.getHoldings());
    }

    public void delete(User user, Holding holding) {
        user.getHoldings().remove(holding);
    }
}
