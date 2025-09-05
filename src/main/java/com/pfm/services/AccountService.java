package com.pfm.services;

import com.pfm.models.Account;

import java.util.List;
import java.util.Optional;

public interface AccountService {
    List<Account> getAllAccounts();

    Account getAccountById(String id);

    List<Account> getAllAccountsByUserId(String userId);

    Account addAccount(Account account);

    Account updateAccountById(String id, Account updated);

    void deleteAccountById(String id);
}
