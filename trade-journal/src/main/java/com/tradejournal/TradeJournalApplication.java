package com.tradejournal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
public class TradeJournalApplication {

	public static void main(String[] args) {
		SpringApplication.run(TradeJournalApplication.class, args);
		System.out.println("Trade Journal Application has started successfully.");
	}

}
