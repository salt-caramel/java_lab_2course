package ru.tkachenko.dataaccess.entities;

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
public class BaseInWarehouseEntityNoGeneratedId extends BaseInWarehouseEntity{
    @Id
    protected UUID id;
}
