package com.pfm.repositories;

import com.pfm.constants.TransactionType;
import com.pfm.models.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {

    // Query by naming convention - Spring Data generates implementation automatically
    List<Transaction> findByUser(String user);

    List<Transaction> findByUserAndType(String user, TransactionType type);

    List<Transaction> findByUserAndCategory(String user, String category);

    // Custom queries using @Query annotation
    @Query("{ 'user': ?0, 'txn_date': { $gte: ?1, $lte: ?2 } }")
    List<Transaction> findByUserAndDateRange(String user, LocalDateTime startDate, LocalDateTime endDate);

    @Query("{ 'user': ?0, 'txn_amount': { $gte: ?1 } }")
    List<Transaction> findByUserAndAmountGreaterThan(String user, BigDecimal amount);

    // Complex aggregation example
    @Query(value = "{ 'user': ?0, 'txn_type': 'EXPENSE' }",
            fields = "{ 'txn_category': 1, 'txn_amount': 1, '_id': 0 }")
    List<Transaction> findExpensesByCategoryForUser(String user);
}
