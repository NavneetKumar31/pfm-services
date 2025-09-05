package com.pfm.services.serviceImpls;

import com.pfm.constants.TransactionType;
import com.pfm.dtos.TransactionResponse;
import com.pfm.exceptions.DbAccessException;
import com.pfm.exceptions.ResourceNotFound;
import com.pfm.models.AuditLog;
import org.springframework.dao.DataAccessException;
import com.pfm.models.Transaction;
import com.pfm.repositories.TransactionRepository;
import com.pfm.services.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TransactionServiceImpl implements TransactionService {

    private static final Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);
    private final TransactionRepository transactionRepository;

    /**
     * Constructor-based dependency injection
     * Learning Point: Preferred over @Autowired on fields
     * Benefits: Immutable dependencies, easier testing, explicit dependencies
     */
    @Autowired
    public TransactionServiceImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public List<TransactionResponse> getAllTransactions() {
        logger.info("fetching all the transactions from database.");

        try {
            List<Transaction> transactions = transactionRepository.findAll();

            if (transactions.isEmpty()) {
                throw new ResourceNotFound("No transactions found.");
            }

            return transactions.stream()
                    .map(TransactionResponse::from)
                    .collect(Collectors.toList());
        } catch (DataAccessException ex) {
            logger.error("Unable to fetch transaction from database", ex);
            throw new DbAccessException("Unable to fetch transactions from DB", ex);
        }
    }

    @Override
    public Optional<TransactionResponse> getTransactionById(String id) {
        logger.info("Retrieving transaction with ID: {}", id);

        try {
            return transactionRepository.findById(id)
                    .map(TransactionResponse::from);
        } catch (DataAccessException ex) {
            logger.error("Database error while retrieving transaction: {}", id, ex);
            throw new DbAccessException("Failed to retrieve transaction", ex);
        }
    }

    @Override
    public TransactionResponse addTransaction(Transaction transaction) {
        logger.info("Creating new transaction for user: {}", transaction.getUser());

        try {
            // Business validation
            validateTransaction(transaction);

            transaction.setLogs(AuditLog.newLog("system"));

            // Save entity
            Transaction savedTransaction = transactionRepository.save(transaction);

            // Convert to DTO and return
            return TransactionResponse.from(savedTransaction);
        } catch (DataAccessException ex) {
            logger.error("Database error while creating transaction", ex);
            throw new DbAccessException("Failed to create transaction", ex);
        }
    }

    @Override
    public TransactionResponse updateTransactionById(String id, Transaction updated) {
        logger.info("Updating transaction with ID: {}", id);

        try {
            // Validate update data
            validateTransaction(updated);

            return transactionRepository.findById(id)
                    .map(existing -> {
                        // Update only allowed fields
                        existing.setCategory(updated.getCategory());
                        existing.setTitle(updated.getTitle());
                        existing.setDescription(updated.getDescription());
                        existing.setAmount(updated.getAmount());
                        existing.setTimeStamp(updated.getTimeStamp());
                        existing.setLogs(updated.getLogs().modifiedBy("navneet - updated"));

                        // Save and return DTO
                        Transaction saved = transactionRepository.save(existing);

                        logger.info("[Success] updated transaction with ID -> {}", id);
                        return TransactionResponse.from(saved);
                    })
                    .orElseThrow(() -> {
                        logger.error("[Error] unable to update transaction with ID -> {}", id);
                        return new ResourceNotFound("[Error] unable to update transaction with ID ->  " + id);
                    });
        } catch (DataAccessException ex) {
            logger.error("Database error while updating transaction: {}", id, ex);
            throw new DbAccessException("Failed to update transaction", ex);
        }
    }

    @Override
    public void deleteTransactionById(String id) {
        logger.info("Deleting transaction with ID: {}", id);

        try {
            // Check if transaction exists
            if (!transactionRepository.existsById(id)) {
                throw new ResourceNotFound("Transaction not found with ID ->  " + id);
            }

            transactionRepository.deleteById(id);
            logger.info("Successfully deleted transaction: {}", id);

        } catch (DataAccessException ex) {
            logger.error("Database error while deleting transaction: {}", id, ex);
            throw new DbAccessException("Failed to delete transaction", ex);
        }
    }

    @Override
    public List<TransactionResponse> getAllTransactionsByUserID(String userId) {
        return transactionRepository.findByUser(userId)
                .stream()
                .map(TransactionResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionResponse> getAllTransactionsByUserIDAndType(String userId, String type) {

        logger.debug("Retrieving transactions for user: {}", userId);

        if (userId == null || userId.trim().isEmpty()) {
            throw new ResourceNotFound("User ID cannot be null or empty.");
        }

        try {
            TransactionType transactionType = TransactionType.valueOf(type.toUpperCase());
            return transactionRepository.findByUserAndType(userId, transactionType)
                    .stream()
                    .map(TransactionResponse::from)
                    .collect(Collectors.toList());
        } catch (DataAccessException ex) {
            logger.error("Database error while retrieving user transactions: {}", userId, ex);
            throw new DbAccessException("Failed to retrieve data", ex);
        }
    }

    @Override
    public List<TransactionResponse> getAllTransactionsByUserIDAndCategory(String userId, String category) {
        return transactionRepository.findByUserAndCategory(userId, category)
                .stream()
                .map(TransactionResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionResponse> getAllTransactionsByUserIDAndDateRange(String userId,
                                                                    LocalDateTime startDate,
                                                                    LocalDateTime endDate) {
        return transactionRepository.findByUserAndDateRange(userId, startDate, endDate)
                .stream()
                .map(TransactionResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal getTotalExpenseByUserId(String userId) {
        return transactionRepository.findByUserAndType(userId, TransactionType.EXPENSE)
                .stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getTotalIncomeByUserId(String userId) {
        return transactionRepository.findByUserAndType(userId, TransactionType.INCOME)
                .stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getBalanceByUserId(String userId) {
        BigDecimal totalIncome = getTotalIncomeByUserId(userId);
        BigDecimal totalExpenses = getTotalExpenseByUserId(userId);
        return totalIncome.subtract(totalExpenses);
    }

    /**
     * Private method for business validation
     * Learning Point: Keep validation logic separate and reusable
     */
    private void validateTransaction(Transaction transaction) {
        if (transaction.getUser() == null || transaction.getUser().trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (transaction.getType() == null) {
            throw new IllegalArgumentException("Transaction type is required");
        }

        if (transaction.getCategory() == null) {
            throw new IllegalArgumentException("Transaction category is required");
        }

        if (transaction.getAccount() == null || transaction.getAccount().trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction account is required");
        }

        if (transaction.getTitle() == null || transaction.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction title is required");
        }

        if (transaction.getAmount() == null || transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be positive");
        }
    }
}
