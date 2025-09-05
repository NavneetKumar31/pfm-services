package com.pfm.dtos;

import com.pfm.constants.TransactionType;
import com.pfm.models.AuditLog;
import com.pfm.models.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        String id,
        String user,
        String type,
        String category,
        String account,
        String title,
        String description,
        BigDecimal amount,
        LocalDateTime timeStamp,
        boolean isExpense,
        boolean isIncome,
        boolean isTransfer,
        AuditLog _logs
) {
    // Factory method to create from entity
    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getUser(),
                transaction.getType().getDisplayName(),
                transaction.getCategory().getTitle(),
                transaction.getAccount(),
                transaction.getTitle(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getTimeStamp(),
                transaction.isExpense(),
                transaction.isIncome(),
                transaction.isTransfer(),
                transaction.getLogs()
        );
    }
}
