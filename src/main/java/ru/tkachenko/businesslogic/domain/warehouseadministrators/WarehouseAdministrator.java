package ru.tkachenko.businesslogic.domain.warehouseadministrators;

import lombok.Getter;

import java.util.UUID;

public class WarehouseAdministrator {
    @Getter
    private UUID warehouseAdministratorId = UUID.randomUUID();
}
