package ru.tkachenko.dataaccess.entities;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Getter
@NoArgsConstructor
@MappedSuperclass
@SuperBuilder
public abstract class BaseInWarehouseEntityGeneratedId extends BaseInWarehouseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    protected UUID id;
}
