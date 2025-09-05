package com.pfm.models;

import com.pfm.constants.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Document( collection = "transactions" )
@Data
@NoArgsConstructor
@AllArgsConstructor
public class
Transaction {
    @Id
    private String id;

    @Field("user")
    private String user;

    @Field("txn_type")
    private TransactionType type;

    @DBRef
    private Category category;

    @Field("txn_source_account")
    private String account;

    @Field("txn_title")
    private String title;

    @Field("txn_description")
    private String description;

    @Field("txn_amount")
    private BigDecimal amount;

    @Field("txn_timeStamp")
    private LocalDateTime timeStamp;

    @Field("_logs")
    private AuditLog logs;

    public boolean isExpense() {
        return type == TransactionType.EXPENSE;
    }

    public boolean isIncome() {
        return type == TransactionType.INCOME;
    }

    public boolean isTransfer() {
        return type == TransactionType.TRANSFER;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + id + '\'' +
                ", user='" + user + '\'' +
                ", amount=" + amount +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", type=" + type +
                ", category='" + category + '\'' +
                '}';
    }
}
