package ru.tkachenko.businesslogic.domain.warehouseadministrators.entities;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class WarehouseAdministrator {
    private UUID id;
    private String name;
}
