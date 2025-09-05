package com.pfm.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@Document(   collection = "accounts" )
public class Account {

    @Id
    private String id;

    private String user;

    @Field("acc_title")
    private String title;

    @Field("acc_number")
    private String accountNumber;

    private BigDecimal balance;

    @Field("_logs")
    private AuditLog log;
}
