package ru.tkachenko.dataaccess.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@NoArgsConstructor
@MappedSuperclass
@SuperBuilder
public abstract class BaseInWarehouseEntity {
    @CreationTimestamp
    @Column(name="created_at")
    @Setter
    protected Instant createdAt;
    @UpdateTimestamp
    @Column(name="updated_at")
    protected Instant updatedAt;
    protected Boolean removed = false;
}
