package com.tradejournal.service;


import com.tradejournal.model.Account;
import com.tradejournal.model.User;
import com.tradejournal.repository.AccountRepository;
import com.tradejournal.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final CurrentUserService currentUserService;

    public Account getAccount() {
        User user = currentUserService.getCurrentUser();
        return accountRepository.findByUser(user)
                .orElseGet(() -> {
                    Account newAccount = Account.builder()
                            .user(user)
                            .balance(0.0)
                            .build();
                    return accountRepository.save(newAccount);
                });
    }

    public Account updateBalance(double newBalance) {
        Account account = getAccount();
        account.setBalance(newBalance);
        return accountRepository.save(account);
    }

    public Account addFunds(double amount) {
        Account account = getAccount();
        account.setBalance(account.getBalance() + amount);
        return accountRepository.save(account);
    }

    public Account withdrawFunds(double amount) {
        Account account = getAccount();
        if (account.getBalance() < amount) {
            throw new RuntimeException("Insufficient funds");
        }
        account.setBalance(account.getBalance() - amount);
        return accountRepository.save(account);
    }

    public Account updateAccount(Account account) {
        User user = currentUserService.getCurrentUser();
        Account existingAccount = accountRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Account not found for user: " + user.getUsername()));
        existingAccount.setUser(user); // Ensure the user is set correctly
        return accountRepository.save(existingAccount);
    }
}