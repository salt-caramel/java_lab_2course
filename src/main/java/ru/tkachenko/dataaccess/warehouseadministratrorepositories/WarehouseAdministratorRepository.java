package ru.tkachenko.dataaccess.warehouseadministratrorepositories;

import ru.tkachenko.businesslogic.domain.warehouseadministrators.WarehouseAdministrator;

import java.util.UUID;

public interface WarehouseAdministratorRepository {
    WarehouseAdministrator getById(UUID warehouseAdministratorId);
    void add(WarehouseAdministrator warehouseAdministrator);
    void deleteById(UUID warehouseAdministratorId);
}
