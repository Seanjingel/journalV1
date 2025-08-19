package com.tradejournal.controller;

import com.tradejournal.dto.ApiResponse;
import com.tradejournal.model.Account;
import com.tradejournal.service.AccountService;
import com.tradejournal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
//@CrossOrigin(origins = "http://localhost:3000")
public class AccountController {

    private final AccountService accountService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<Account>> getAccount() {
        var user = userService.getCurrentUser();
        Account account = accountService.getAccount();
        ApiResponse<Account> response = ApiResponse.success("Account retrieved successfully", account);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/update-account")
    public ResponseEntity<ApiResponse<Account>> updateAccount(@RequestBody Account account) {
        Account updatedAccount = accountService.updateAccount(account);
        return ResponseEntity.ok(ApiResponse.success("Account updated successfully", updatedAccount));
    }
    

    @PostMapping("/add-funds")
    public ResponseEntity<ApiResponse<Account>> addFunds(@RequestParam double amount) {
        Account updatedAccount = accountService.addFunds(amount);
        return ResponseEntity.ok(ApiResponse.success("Funds added successfully", updatedAccount));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<Account>> withdrawFunds(@RequestParam double amount) {
        Account updatedAccount = accountService.withdrawFunds(amount);
        return ResponseEntity.ok(ApiResponse.success("Funds withdrawn successfully", updatedAccount));
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<Account>> updateBalance(@RequestParam double balance) {
        Account updatedAccount = accountService.updateBalance(balance);
        return ResponseEntity.ok(ApiResponse.success("Account balance updated successfully", updatedAccount));
    }
}
