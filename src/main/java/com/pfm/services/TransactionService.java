package com.pfm.services;

import com.pfm.dtos.TransactionResponse;
import com.pfm.models.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionService {
    // Basic CRUD operations
    List<TransactionResponse> getAllTransactions();

    Optional<TransactionResponse> getTransactionById(String id);

    TransactionResponse addTransaction(Transaction transaction);

    TransactionResponse updateTransactionById(String id, Transaction updatedTransaction);

    void deleteTransactionById(String id);

    // Business operations
    List<TransactionResponse> getAllTransactionsByUserID(String userId);

    List<TransactionResponse> getAllTransactionsByUserIDAndType(String userId, String type);

    List<TransactionResponse> getAllTransactionsByUserIDAndCategory(String userId, String category);

    List<TransactionResponse> getAllTransactionsByUserIDAndDateRange(String userId,
                                                             LocalDateTime startDate,
                                                             LocalDateTime endDate);

    // Business calculations
    BigDecimal getTotalExpenseByUserId(String userId);

    BigDecimal getTotalIncomeByUserId(String userId);

    BigDecimal getBalanceByUserId(String userId);
}
