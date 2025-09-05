package com.pfm.controllers;

import com.pfm.dtos.ApiResponse;
import com.pfm.dtos.ResponseBuilder;
import com.pfm.dtos.TransactionResponse;
import com.pfm.models.Transaction;
import com.pfm.services.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/pfm/api/v1/transactions")
@CrossOrigin(origins = "*") // For development - restrict in production
public class TransactionController {

    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);
    private final TransactionService transactionService;

    @Autowired
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * fetch all the transactions
     * GET /api/transactions
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactions() {
        logger.info("[GET] Get request to fetch all transactions.");
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        transactionService.getAllTransactions(),
                        "[SUCCESS] Fetched all transactions from DB."
                )
        );
    }

    /**
     * Create a new transaction
     * POST /api/transactions
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TransactionResponse>> createTransaction(@RequestBody Transaction transaction) {
        logger.info("[POST] Get request to add new transaction with title -> {}", transaction.getTitle());

        TransactionResponse saved = transactionService.addTransaction(transaction);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        saved,
                        "[SUCCESS] Added transaction with ID -> " + saved.id()
                )
        );
    }

    /**
     * Get transaction by ID
     * GET /api/transactions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionForId(@PathVariable String id) {
        logger.info("[GET] Get request to fetch transaction with ID -> {}", id);
        return transactionService.getTransactionById(id)
                .map(transaction -> ResponseEntity.ok(
                        ResponseBuilder.success(
                                transaction,
                                "[SUCCESS] Fetched transaction with ID -> " + id
                        ))
                )
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update transaction
     * PUT /api/transactions/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> updateTransaction(
            @PathVariable String id,
            @RequestBody Transaction transaction) {
        logger.info("[PUT] Get request to update transaction with ID -> {}", id);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        transactionService.updateTransactionById(id, transaction),
                        "[Success] Updated transaction with ID -> " + id
                )
        );
    }

    /**
     * Delete transaction
     * DELETE /api/transactions/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> deleteTransaction(@PathVariable String id) {
        logger.info("[DELETE] Get request to delete transaction with ID -> {}", id);

        transactionService.deleteTransactionById(id);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        null,
                        "[Success] Deleted transaction with ID -> " + id
                )
        );
    }

    /**
     * Get all transactions for a user
     * GET /api/transactions/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionsForUserID(@PathVariable String userId) {
        logger.info("[GET] Get request to fetch transaction with userId -> {}", userId);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        transactionService.getAllTransactionsByUserID(userId),
                        "[SUCCESS] Fetched transactions with  userId -> " + userId
                )
        );
    }

    /**
     * Get transactions by type
     * GET /api/transactions/user/{userId}/type/{type}
     */
    @GetMapping("/user/{userId}/type/{type}")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionsByUserAndType(
            @PathVariable String userId,
            @PathVariable String type)
    {
        logger.info("[GET] Get request to fetch transactions with userId, type -> {}, {}", userId, type);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        transactionService.getAllTransactionsByUserIDAndType(userId, type),
                        "[SUCCESS] Fetched transactions with  userId -> " + userId
                )
        );
    }

    /**
     * Get transactions by date range
     * GET /api/transactions/user/{userId}/daterange?start=...&end=...
     */
    @GetMapping("/user/{userId}/daterange")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionsByUserAndDateRange(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end)
    {
        logger.info("[GET] Get request to fetch transactions with userId - {}, range -> {} - {}", userId, start, end);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        transactionService.getAllTransactionsByUserIDAndDateRange(userId, start, end),
                        "[SUCCESS] Fetched transactions with  userId -> " + userId
                )
        );
    }

    /**
     * Get user's total expenses
     * GET /api/transactions/user/{userId}/total-expenses
     */
    @GetMapping("/user/{userId}/total-expenses")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalExpenseForUser(@PathVariable String userId) {
        logger.info("[GET] Get request to fetch total expense for userId -> {}", userId);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        transactionService.getTotalExpenseByUserId(userId),
                        "[SUCCESS] Fetched total expense for userId -> " + userId
                )
        );
    }

    /**
     * Get user's total income
     * GET /api/transactions/user/{userId}/total-income
     */
    @GetMapping("/user/{userId}/total-income")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalIncomeForUser(@PathVariable String userId) {
        logger.info("[GET] Get request to fetch total income for userId -> {}", userId);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        transactionService.getTotalIncomeByUserId(userId),
                        "[SUCCESS] Fetched total income for userId -> " + userId
                )
        );
    }

    /**
     * Get user's net balance
     * GET /api/transactions/user/{userId}/net-balance
     */
    @GetMapping("/user/{userId}/net-balance")
    public ResponseEntity<ApiResponse<BigDecimal>> getBalanceForUser(@PathVariable String userId) {
        logger.info("[GET] Get request to fetch net balance for userId -> {}", userId);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        transactionService.getBalanceByUserId(userId),
                        "[SUCCESS] Fetched net balance for userId -> " + userId
                )
        );
    }
}
