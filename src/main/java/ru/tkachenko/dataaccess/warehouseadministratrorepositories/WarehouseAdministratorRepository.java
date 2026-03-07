package ru.tkachenko.dataaccess.warehouseadministratrorepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.warehouseadministrators.WarehouseAdministrator;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.UUID;

public interface WarehouseAdministratorRepository {
    WarehouseAdministrator getById(UUID warehouseAdministratorId) throws EntiyNotFoundException;
    void add(WarehouseAdministrator warehouseAdministrator) throws IllegalArgumentException;
    void deleteById(UUID warehouseAdministratorId);
    void update(WarehouseAdministrator newWarehouseAdministrator) throws IllegalArgumentException, EntiyNotFoundException;
    Collection<WarehouseAdministrator> getAll();
}
