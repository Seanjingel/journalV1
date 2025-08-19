package com.tradejournal.controller;

import com.tradejournal.model.Fund;
import com.tradejournal.exception.ResourceNotFoundException;
import com.tradejournal.service.FundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.http.ResponseEntity.ok;


@RestController
@RequestMapping("/api/funds")
public class FundController {
    
    
    @Autowired
    private FundService fundService;
    
    
    @GetMapping("/funds")
    public ResponseEntity<List<Fund>> getAllFunds() {
        return ResponseEntity.ok(fundService.getAllFunds());
    } 
    
    @PostMapping("/funds")
    public ResponseEntity<Fund> createFund(Fund fund) {
        return ok(fundService.addFund(fund));
    }
    @GetMapping("/funds/{date-Range}")
    public ResponseEntity<List<Fund>>
    filterByDateRange(@RequestParam String startDate, @RequestParam String endDate) {
        List<Fund> funds = fundService.getAllFunds().stream()
                .filter(fund -> {
                    LocalDate start = LocalDate.parse(startDate);
                    LocalDate end = LocalDate.parse(endDate);
                    LocalDate fundDate = fund.getAddedTime().toLocalDate();
                    return (fundDate.isEqual(start) || fundDate.isAfter(start)) &&
                           (fundDate.isEqual(end) || fundDate.isBefore(end));
                })
                .toList();
        if (funds.isEmpty()) {
            throw new ResourceNotFoundException("No funds found in the specified date range.");
        }
        return ok(funds);
    }
    
    
    
}
