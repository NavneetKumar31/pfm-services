package com.pfm.models;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@ToString
public final class AuditLog {

    @Field("_version")
    private Integer version;

    @Field("created_on")
    private LocalDateTime createdOn;

    @Field("created_by")
    private String createdBy;

    @Field("last_modified_on")
    private LocalDateTime lastModifiedOn;

    @Field("last_modified_by")
    private String lastModifiedBy;

    private AuditLog(Integer version, LocalDateTime createdOn, String createdBy,
                     LocalDateTime lastModifiedOn, String lastModifiedBy) {
        this.version = version;
        this.createdOn = createdOn;
        this.createdBy = createdBy;
        this.lastModifiedOn = lastModifiedOn;
        this.lastModifiedBy = lastModifiedBy;
    }

    public static AuditLog newLog(String createdBy) {
        Objects.requireNonNull(createdBy, "createdBy");
        return new AuditLog(1, LocalDateTime.now(), createdBy, LocalDateTime.now(), createdBy);
    }

    /** returns a new instance with version++ and modified fields set */
    public AuditLog modifiedBy(String user) {
        Objects.requireNonNull(user, "user");
        return new AuditLog(
                (this.version == null ? 1 : this.version + 1),
                this.createdOn, this.createdBy,
                LocalDateTime.now(), user
        );
    }
}
