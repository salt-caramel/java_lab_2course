package ru.tkachenko.dataaccess.warehouseadministratrorepositories;

import ru.tkachenko.businesslogic.domain.warehouseadministrators.WarehouseAdministrator;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class WarehouseAdministratorInMemoryRepository implements WarehouseAdministratorRepository{

    private HashMap<UUID, WarehouseAdministrator> repository = new HashMap<>();

    @Override
    public WarehouseAdministrator getById(UUID warehouseAdministratorId) throws EntiyNotFoundException {
        if (!repository.containsKey(warehouseAdministratorId)) throw new EntiyNotFoundException("данных по данному системному аддминистратору не найдено");
        return repository.get(warehouseAdministratorId);
    }

    @Override
    public void add(WarehouseAdministrator warehouseAdministrator) throws IllegalArgumentException{
        if (warehouseAdministrator == null) throw new IllegalArgumentException("администратор склада не может быть полем null");
        repository.put(warehouseAdministrator.getWarehouseAdministratorId(), warehouseAdministrator);
    }

    @Override
    public void deleteById(UUID warehouseAdministratorId) {
        repository.remove(warehouseAdministratorId);
    }

    @Override
    public void update(WarehouseAdministrator newWarehouseAdministrator) throws IllegalArgumentException, EntiyNotFoundException {
        if (newWarehouseAdministrator == null) throw new IllegalArgumentException("администратор склада не может быть полем null");
        if (!repository.containsKey(newWarehouseAdministrator.getWarehouseAdministratorId())) throw new EntiyNotFoundException("данных по данному системному аддминистратору не найдено");
        repository.put(newWarehouseAdministrator.getWarehouseAdministratorId(), newWarehouseAdministrator);
    }

    @Override
    public Collection<WarehouseAdministrator> getAll() {
        return repository.values();
    }
}
