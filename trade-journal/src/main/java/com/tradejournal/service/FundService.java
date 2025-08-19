package com.tradejournal.service;

import com.tradejournal.model.Fund;
import com.tradejournal.repository.FundRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class FundService {
    
    @Autowired
    private FundRepository fundRepository;

    public Fund addFund(Fund fund) {
        return fundRepository.save(fund);
    }

    // Get all funds
    public List<Fund> getAllFunds() {
        return fundRepository.findAll();
    }
    

    // Update fund
    public Fund updateFund(Fund fund) {
        if (fund.getId() == null || !fundRepository.existsById(fund.getId())) {
            throw new IllegalArgumentException("Fund not found or ID is missing.");
        }
        return fundRepository.save(fund);
    }

    // Delete fund by ID
    public void deleteFundById(Long id) {
        if (!fundRepository.existsById(id)) {
            throw new IllegalArgumentException("Fund not found.");
        }
        fundRepository.deleteById(id);
    }
    
    
        
    
    
    
    


    
}
