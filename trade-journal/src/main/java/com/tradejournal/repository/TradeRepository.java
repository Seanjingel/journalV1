package com.tradejournal.repository;

import com.tradejournal.model.Trade;
import com.tradejournal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TradeRepository extends JpaRepository<Trade, Long> {

    List<Trade> findAllByUser(User user);
    Optional<Trade> findByIdAndUser(Long id, User user);
    Optional<Trade> findTopByUserOrderByIdDesc(User user); 
    
}
