package ru.tkachenko.businesslogic.domain.warehouseadministrators.entities;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor
public class WarehouseAdministrator {
    private UUID id;
    private String name;
}
