package ru.tkachenko.businesslogic.domain.warehouseadministrators;

import java.util.UUID;

public class WarehouseAdministrator {
    private UUID warehouseAdministratorId;

    public WarehouseAdministrator(){
        warehouseAdministratorId = UUID.randomUUID();
    }
}
