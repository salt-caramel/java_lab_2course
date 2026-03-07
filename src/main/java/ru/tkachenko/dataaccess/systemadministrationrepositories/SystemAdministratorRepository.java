package ru.tkachenko.dataaccess.systemadministrationrepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.systemadministrators.SystemAdministrator;
import ru.tkachenko.businesslogic.domain.warehouseadministrators.WarehouseAdministrator;
import ru.tkachenko.dataaccess.EntiyNotFoundException;
import ru.tkachenko.dataaccess.carsinordersrepositories.CarInOrdersRepository;

import java.util.Collection;
import java.util.UUID;

public interface SystemAdministratorRepository {
    SystemAdministrator getById(UUID systemAdministratorId) throws EntiyNotFoundException;
    void add(SystemAdministrator systemAdministrator) throws IllegalArgumentException;
    void deleteById(UUID systemAdministratorId);
    void update(SystemAdministrator newSystemAdministrator) throws IllegalArgumentException, EntiyNotFoundException;
    Collection<SystemAdministrator> getAll();
}
