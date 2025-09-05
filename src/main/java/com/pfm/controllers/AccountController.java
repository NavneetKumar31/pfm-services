package com.pfm.controllers;

import com.pfm.dtos.ApiResponse;
import com.pfm.dtos.ResponseBuilder;
import com.pfm.models.Account;
import com.pfm.services.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pfm/api/v1/accounts")
@CrossOrigin(origins = "*") // For development - restrict in production
public class AccountController {

    private static final Logger logger = LoggerFactory.getLogger(AccountController.class);
    private final AccountService accountService;

    @Autowired
    public AccountController(AccountService service) {
        this.accountService = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Account>>> getAccounts() {
        logger.info("Get request to fetch all accounts.");
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        accountService.getAllAccounts(),
                        "[SUCCESS] Fetched all accounts."
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Account>> getAccountById(@PathVariable String id) {
        logger.info("Get request to fetch account with ID -> {}", id);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        accountService.getAccountById(id),
                        "[SUCCESS] Fetched account with ID -> " + id
                )
        );
    }

    @GetMapping("/byUser/{userId}")
    public ResponseEntity<ApiResponse<List<Account>>> getAccountsForUser(@PathVariable String userId) {
        logger.info("Get request to fetch account with userID -> {}", userId);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        accountService.getAllAccountsByUserId(userId),
                        "[SUCCESS] Fetched account with userId -> " + userId
                )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Account>> createAccount(@RequestBody Account account) {
        logger.info("Get request to fetch account with title -> {}", account.getTitle());

        Account saved = accountService.addAccount(account);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        saved,
                        "[SUCCESS] Added account with ID -> " + saved.getId()
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Account>> updateAccount(@PathVariable String id, @RequestBody Account updated) {
        logger.info("Get request to update account with ID -> {}", id);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        accountService.updateAccountById(id, updated),
                        "[SUCCESS] Updated account with ID -> " + id
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Account>> deleteAccount(@PathVariable String id) {
        logger.info("Get request to delete account with ID -> {}", id);

        accountService.deleteAccountById(id);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        null,
                        "[SUCCESS] Deleted account with ID -> " + id
                )
        );
    }
}
