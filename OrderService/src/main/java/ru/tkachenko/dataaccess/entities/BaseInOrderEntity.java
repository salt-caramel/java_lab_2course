package ru.tkachenko.dataaccess.entities;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Getter
@NoArgsConstructor
@MappedSuperclass
@SuperBuilder
public abstract class BaseInOrderEntity {
    @CreationTimestamp
    @Column(name="created_at")
    @Setter
    protected Instant createdAt;
    @UpdateTimestamp
    @Column(name="updated_at")
    protected Instant updatedAt;
    protected boolean removed = false;
}
