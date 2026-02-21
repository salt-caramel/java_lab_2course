package ru.tkachenko.dataaccess.systemadministrationrepositories;

import ru.tkachenko.businesslogic.domain.systemadministrators.SystemAdministrator;
import ru.tkachenko.businesslogic.domain.warehouseadministrators.WarehouseAdministrator;

import java.util.UUID;

public interface SystemAdministratorRepository {
    SystemAdministrator getById(UUID systemAdministratorId);
    void add(SystemAdministrator systemAdministrator);
    void deleteById(UUID systemAdministratorId);
}
