package com.tradejournal.service;

import com.tradejournal.model.Trade;
import com.tradejournal.model.User;
import com.tradejournal.repository.TradeRepository;
import com.tradejournal.security.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class TradeService {

    @Autowired
    private TradeRepository tradeRepository;

    @Autowired
    private CurrentUserService currentUserService;

    public Trade addTrade(Trade trade) {
        User currentUser = currentUserService.getCurrentUser();
        trade.setUser(currentUser);
        // Case 1: If user provides exit price and exit quantity at creation, calculate PnL for full exit
        if (trade.getExitPrice() != null && trade.getExitPrice() > 0 && trade.getExitQuantity() != null && trade.getExitQuantity() > 0) {
            double pnl = (trade.getExitPrice() - trade.getEntryPrice()) * trade.getExitQuantity();
            trade.setProfitOrLoss(pnl);
            int openQty = trade.getQuantity() - trade.getExitQuantity();
            trade.setOpenQuantity(openQty);
        } else {
            trade.setProfitOrLoss(0.0);
            trade.setOpenQuantity(trade.getQuantity());
        }
        if (trade.getEntryDate() == null) {
            trade.setEntryDate(LocalDateTime.now());
        }
        if (trade.getOpenQuantity() > 0) {
            trade.setStatus("OPEN");
        } else {
            trade.setStatus("CLOSED");
        }
        trade.setQuantity(trade.getQuantity());
        
        return tradeRepository.save(trade);
    }

    public List<Trade> getAllTrades() {
        User currentUser = currentUserService.getCurrentUser();
        List<Trade> trades = tradeRepository.findAllByUser(currentUser);
        for (Trade trade : trades) {
            if (trade.getOpenQuantity() > 0) {
                trade.setStatus("OPEN");
            } else {
                trade.setStatus("CLOSED");
            }
        }
        return trades;
    }

    public void deleteLastTrade() {
        User currentUser = currentUserService.getCurrentUser();
        // Find the last trade for the current user and delete it

        tradeRepository.findAll().stream()
                .max(Comparator.comparing(Trade::getId))
                .ifPresent(tradeRepository::delete);
    }

    public void deleteTradeById(Long id) {
        tradeRepository.deleteById(id);
    }

    public List<Trade> getTradesByType(String type) {
        User currentUser = currentUserService.getCurrentUser();
        return tradeRepository.findAllByUser(currentUser).stream()
                .filter(trade -> trade.getType().equalsIgnoreCase(type))
                .toList();
    }

    public Trade getTradeById(Long id) {
        User currentUser = currentUserService.getCurrentUser();
        Trade trade = tradeRepository.findAllByUser(currentUser).stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Trade not found with id: " + id));
        if (trade.getOpenQuantity() > 0) {
            trade.setStatus("OPEN");
        } else {
            trade.setStatus("CLOSED");
        }
        return trade;
    }

    public Trade updateTrade(Long id, Trade tradeDetails) {
        User currentUser = currentUserService.getCurrentUser();
        Trade existingTrade = tradeRepository.findAllByUser(currentUser).stream()
                .filter(trade -> trade.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Trade not found with id: " + id));

        // Case 2: If user provides exit quantity and exit price in update, calculate PnL for exited quantity only
        if (tradeDetails.getExitQuantity() != null && tradeDetails.getExitQuantity() > 0 && tradeDetails.getExitPrice() != null && tradeDetails.getExitPrice() > 0) {
            Integer previousOpenQuantity = existingTrade.getOpenQuantity();
            Integer exitQuantity = tradeDetails.getExitQuantity();
            existingTrade.setExitQuantity(exitQuantity);
            int newOpenQuantity = previousOpenQuantity - exitQuantity;
            existingTrade.setOpenQuantity(newOpenQuantity);
            existingTrade.setExitPrice(tradeDetails.getExitPrice());
            Double pnl = (tradeDetails.getExitPrice() - existingTrade.getEntryPrice()) * exitQuantity;
            Double currentPnl = existingTrade.getProfitOrLoss() != null ? existingTrade.getProfitOrLoss() : 0.0;
            existingTrade.setProfitOrLoss(currentPnl + pnl);
        }
        if (existingTrade.getOpenQuantity() > 0) {
            existingTrade.setStatus("OPEN");
        } else {
            existingTrade.setStatus("CLOSED");
        }
        if (tradeDetails.getExitDate() != null) {
            existingTrade.setExitDate(tradeDetails.getExitDate());
        }
        if (tradeDetails.getEntryPrice() != null && tradeDetails.getEntryPrice() > 0) {
            existingTrade.setEntryPrice(tradeDetails.getEntryPrice());
        }
        // Only recalculate PnL if exitPrice is not null
        if (existingTrade.getExitPrice() != null && existingTrade.getExitPrice() > 0) {
            Double pnl = (existingTrade.getExitPrice() - existingTrade.getEntryPrice()) * existingTrade.getQuantity();
            existingTrade.setProfitOrLoss(pnl);
        }
        
        if(existingTrade.getStopLoss() != null && existingTrade.getStopLoss() > 0) {
            existingTrade.setStopLoss(tradeDetails.getStopLoss());
        }
        // Add other fields as needed
        return tradeRepository.save(existingTrade);
    }

}
