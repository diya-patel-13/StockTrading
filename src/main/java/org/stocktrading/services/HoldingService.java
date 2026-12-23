package org.stocktrading.services;

import org.stocktrading.models.Holding;
import org.stocktrading.models.OrderType;
import org.stocktrading.models.Stock;
import org.stocktrading.models.User;
import org.stocktrading.repository.HoldingRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public class HoldingService {
    private final HoldingRepository holdingRepository;
    private final UserService userService;
    private final StockService stockService;
    private final OrderService orderService;
    private final StockPriceService stockPriceService;

    public HoldingService(HoldingRepository holdingRepository,UserService userService,
                          StockService stockService,OrderService orderService,StockPriceService stockPriceService)
    {
        this.holdingRepository = holdingRepository;
        this.userService = userService;
        this.stockService = stockService;
        this.orderService = orderService;
        this.stockPriceService = stockPriceService;
    }

    public boolean buyStock(User user, String stockSymbol, int quantity) throws IOException
    {
        if(quantity <= 0) {
            return false;
        }
        Optional<Stock> stock = stockService.findStockBySymbol(stockSymbol);

        if(stock.isEmpty())
        {
            return false;
        }

        stockSymbol = stock.get().getStockSymbol();
        Optional<Holding> existingHolding = holdingRepository.findByStockSymbol(user,stockSymbol);

        if(existingHolding.isPresent() && existingHolding.get().getQuantity() > Integer.MAX_VALUE-quantity)
        {
            return false;
        }
        BigDecimal buyingPrice = stockPriceService.getCurrentPrice(stockSymbol);
        BigDecimal totalAmount = buyingPrice.multiply(BigDecimal.valueOf(quantity));

        if(!userService.deductFunds(user,totalAmount)) {
            return false;
        }

        if(existingHolding.isPresent())
        {
            Holding holding = existingHolding.get();
            BigDecimal averagePrice = calculateAverageBuyingPrice(holding,quantity,buyingPrice);
            holding.setAverageBuyingPrice(averagePrice);
            holding.setQuantity(holding.getQuantity()+quantity);
        }
        else {
            Holding holding = new Holding(stockSymbol,quantity,buyingPrice);
            holdingRepository.save(user,holding);
        }
        orderService.recordOrder(user.getUserId(), stock.get(), OrderType.BUY, quantity, buyingPrice);
        return true;
    }

    public boolean sellStock(User user,String stockSymbol,int quantity) throws IOException
    {
        if(quantity <= 0) {
            return false;
        }

        Optional<Stock> stock = stockService.findStockBySymbol(stockSymbol);

        if(stock.isEmpty())
            return false;

        stockSymbol = stock.get().getStockSymbol();
        Optional<Holding> exisitingHolding = holdingRepository.findByStockSymbol(user,stockSymbol);

        if(exisitingHolding.isEmpty())
        {
            return false;
        }

        Holding holding = exisitingHolding.get();
        if(holding.getQuantity() < quantity) {
            return false;
        }

        BigDecimal sellingPrice = stockPriceService.getCurrentPrice(stockSymbol);
        BigDecimal totalAmount = sellingPrice.multiply(BigDecimal.valueOf(quantity));

        if (!userService.addFunds(user, totalAmount)) {
            return false;
        }

        int remainingQuantity = holding.getQuantity() - quantity;

        if(remainingQuantity == 0)
        {
            holdingRepository.delete(user,holding);
        }
        else {
            holding.setQuantity(remainingQuantity);
        }
        orderService.recordOrder(user.getUserId(), stock.get(), OrderType.SELL, quantity, sellingPrice);
        return true;
    }


    private BigDecimal calculateAverageBuyingPrice(Holding holding, int quantity, BigDecimal amount) {
        BigDecimal oldInvestment = holding.getAverageBuyingPrice().multiply
                (BigDecimal.valueOf(holding.getQuantity()));

        BigDecimal newInvestment = amount.multiply(BigDecimal.valueOf(quantity));

        BigDecimal totalInvestment = oldInvestment.add(newInvestment);

        int totalQuantity = holding.getQuantity() + quantity;

        return totalInvestment.divide(BigDecimal.valueOf(totalQuantity),
                10, RoundingMode.HALF_UP);
    }
}
