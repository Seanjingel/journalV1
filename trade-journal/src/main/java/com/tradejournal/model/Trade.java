package com.tradejournal.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "trades")
public class Trade {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trade_type", nullable = false)
    private String type;

    @Column(name = "entry_price")
    private Double entryPrice;

    @Column(name = "exit_price")
    private Double exitPrice;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "P&L", nullable = false)
    private Double profitOrLoss;

    @Column(name = "notes")
    private String notes;

    @Column(name = "exchange")
    private String exchange;

    @Column(name = "symbol")
    private String symbol;

    @Column(name = "status", nullable = false)
    private String status; // e.g., "OPEN", "CLOSED"

    @Column(name = "entry_date")
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime entryDate;

    @Column(name = "stop_loss")
    private Double stopLoss;

    @Column(name = "exit_date")
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime exitDate;

    @Column(name = "open_quantity")
    private Integer openQuantity;
    
    @Column(name = "exit_quantity")
    private Integer exitQuantity;
    
    @Column(name = "setup")
    private String setup;
    
    @Column(name = "mood")
    private String mood;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}

