package ru.tkachenko.dataaccess.warehouseadministratrorepositories;

import ru.tkachenko.businesslogic.domain.warehouseadministrators.WarehouseAdministrator;

import java.util.HashMap;
import java.util.UUID;

public class WarehouseAdministratorInMemoryRepository implements WarehouseAdministratorRepository{

    private HashMap<UUID, WarehouseAdministrator> repository = new HashMap<>();

    @Override
    public WarehouseAdministrator getById(UUID warehouseAdministratorId) {
        return repository.get(warehouseAdministratorId);
    }

    @Override
    public void add(WarehouseAdministrator warehouseAdministrator) {
        repository.put(warehouseAdministrator.getWarehouseAdministratorId(), warehouseAdministrator);
    }

    @Override
    public void deleteById(UUID warehouseAdministratorId) {
        repository.remove(warehouseAdministratorId);
    }
}
