package ru.tkachenko.dataaccess.systemadministrationrepositories;

import ru.tkachenko.businesslogic.domain.systemadministrators.SystemAdministrator;
import ru.tkachenko.businesslogic.domain.warehouseadministrators.WarehouseAdministrator;

import java.util.HashMap;
import java.util.UUID;

public class SystemAdministratorInMemoryRepository implements SystemAdministratorRepository{

    private HashMap<UUID, SystemAdministrator> repository = new HashMap<>();

    @Override
    public SystemAdministrator getById(UUID systemAdministratorId) {
        return repository.get(systemAdministratorId);
    }

    @Override
    public void add(SystemAdministrator systemAdministrator) {
        repository.put(systemAdministrator.getSystemAdministratorId(), systemAdministrator);
    }

    @Override
    public void deleteById(UUID systemAdministratorId) {
        repository.remove(systemAdministratorId);
    }
}
