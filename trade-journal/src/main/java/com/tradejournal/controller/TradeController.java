package com.tradejournal.controller;


import com.tradejournal.model.Trade;
import com.tradejournal.exception.ResourceNotFoundException;
import com.tradejournal.service.TradeService;
import com.tradejournal.dto.ApiResponse;
import com.tradejournal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api")
//@CrossOrigin(origins = "http://localhost:3000")
public class TradeController {

    @Autowired
    private TradeService tradeService;

    @Autowired
    private UserService userService;



    @GetMapping("/trade")
    public ResponseEntity<ApiResponse<List<Trade>>> getTrades() {
        List<Trade> trades = tradeService.getAllTrades();
        ApiResponse<List<Trade>> response = new ApiResponse<>(true, "Trades retrieved successfully", trades);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trade/{id}")
    public ResponseEntity<ApiResponse<Trade>> getTradeById(@PathVariable Long id) {
        Trade trade = tradeService.getAllTrades().stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found with id: " + id, 404));

        ApiResponse<Trade> response = new ApiResponse<>(true, "Trade retrieved successfully", trade);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trade/symbol/{symbol}")
    public ResponseEntity<ApiResponse<List<Trade>>> getTradesBySymbol(@PathVariable String symbol) {
        List<Trade> trades = tradeService.getAllTrades().stream()
                .filter(trade -> trade.getSymbol().equalsIgnoreCase(symbol))
                .toList();
        if (trades.isEmpty()) {
            throw new ResourceNotFoundException("No trades found for symbol: " + symbol);
        }
        ApiResponse<List<Trade>> response = new ApiResponse<>(true, "Trades for symbol retrieved successfully %s", trades);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trade/type/{type}")
    public ResponseEntity<ApiResponse<List<Trade>>> getTradesByType(@PathVariable String type) {
        List<Trade> trades = tradeService.getTradesByType(type);
        if (trades.isEmpty()) {
            throw new ResourceNotFoundException("No trades found for type: " + type);
        }
        ApiResponse<List<Trade>> response = new ApiResponse<>(true, "Trades for type retrieved successfully", trades);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/trade")
    public ResponseEntity<ApiResponse<Trade>> addTrade(@RequestBody Trade trade) {
        Trade addedTrade = tradeService.addTrade(trade);
        ApiResponse<Trade> response = new ApiResponse<>(true, "Trade added successfully", addedTrade);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/trade/{id}")
    public ResponseEntity<ApiResponse<Trade>> updateTrade(
            @PathVariable Long id,
            @RequestBody Trade tradeDetails) {
        Trade updatedTrade = tradeService.updateTrade(id, tradeDetails);
        ApiResponse<Trade> response = new ApiResponse<>(true, "Trade updated successfully", updatedTrade);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/trade/last")
    public ResponseEntity<ApiResponse<Void>> deleteLast() {
        tradeService.deleteLastTrade();
        ApiResponse<Void> response = new ApiResponse<>(true, "Last trade deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/trade/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTradeById(@PathVariable Long id) {
        boolean exists = tradeService.getAllTrades().stream()
                .anyMatch(trade -> trade.getId().equals(id));
        if (!exists) {
            throw new ResourceNotFoundException("Trade not found with id: " + id);
        }
        tradeService.deleteTradeById(id);
        ApiResponse<Void> response = new ApiResponse<>(true, "Trade deleted successfully with id: " + id, null);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/trade/all")
    public ResponseEntity<ApiResponse<Void>> deleteAllTrades() {
        List<Trade> trades = tradeService.getAllTrades();
        if (trades.isEmpty()) {
            throw new ResourceNotFoundException("No trades found to delete.");
        }
        trades.forEach(trade -> tradeService.deleteTradeById(trade.getId()));
        ApiResponse<Void> response = new ApiResponse<>(true, "All trades deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/total-pnl")
    public ResponseEntity<ApiResponse<Double>> getTotalPnL() {
        double totalPnL = tradeService.getAllTrades().stream()
                .mapToDouble(Trade::getProfitOrLoss)
                .sum();
        ApiResponse<Double> response = new ApiResponse<>(true, "Total PnL calculated successfully", totalPnL);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<Trade>>> filterByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        LocalDateTime start = LocalDateTime.parse(startDate, formatter);
        LocalDateTime end = LocalDateTime.parse(endDate, formatter);

        List<Trade> trades = tradeService.getAllTrades().stream()
                .filter(trade -> trade.getEntryDate().isAfter(start) &&
                        trade.getEntryDate().isBefore(end))
                .toList();

        if (trades.isEmpty()) {
            throw new ResourceNotFoundException("No trades found in the specified date range.", 404);
        }

        ApiResponse<List<Trade>> response = new ApiResponse<>(true, "Trades found in date range", trades);
        return ResponseEntity.ok(response);
    }






}
