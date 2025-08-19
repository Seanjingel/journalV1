package com.tradejournal.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "fund")
public class Fund {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "amount", nullable = false)
    private double amount;
    @Column(name = "fund_time", nullable = false)
    private LocalDateTime addedTime;
    @Column(name = "fund_description")
    private String fundType;
    @Column(name = "notes")
    private String notes;
   
}