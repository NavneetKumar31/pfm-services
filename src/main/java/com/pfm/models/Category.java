package com.pfm.models;

import com.pfm.constants.TransactionType;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@NoArgsConstructor
@Document( collection = "categories" )
public class Category {

    @Id
    private String id;

    private String title;

    private String description;

    @Field("txn_type")
    private TransactionType txnType;

    @Field("_logs")
    private AuditLog logs;
}
