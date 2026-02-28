package ru.tkachenko.dataaccess.systemadministrationrepositories;

import ru.tkachenko.businesslogic.domain.systemadministrators.SystemAdministrator;
import ru.tkachenko.businesslogic.domain.warehouseadministrators.WarehouseAdministrator;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class SystemAdministratorInMemoryRepository implements SystemAdministratorRepository{

    private HashMap<UUID, SystemAdministrator> repository = new HashMap<>();

    @Override
    public SystemAdministrator getById(UUID systemAdministratorId) throws EntiyNotFoundException{
        if (!repository.containsKey(systemAdministratorId)) throw new EntiyNotFoundException("данных по данному системуному администратору не найдено");
        return repository.get(systemAdministratorId);
    }

    @Override
    public void add(SystemAdministrator systemAdministrator) {
        if (systemAdministrator == null) throw new IllegalArgumentException("системный администратор не может быть полем null");
        repository.put(systemAdministrator.getSystemAdministratorId(), systemAdministrator);
    }

    @Override
    public void deleteById(UUID systemAdministratorId) {
        repository.remove(systemAdministratorId);
    }

    @Override
    public void update(SystemAdministrator newSystemAdministrator) throws IllegalArgumentException, EntiyNotFoundException {
        if (newSystemAdministrator == null) throw new IllegalArgumentException("системный администратор не может быть полем null");
        if (!repository.containsKey(newSystemAdministrator.getSystemAdministratorId())) throw new EntiyNotFoundException("данных по данному системуному администратору не найдено");
        repository.put(newSystemAdministrator.getSystemAdministratorId(), newSystemAdministrator);
    }

    @Override
    public Collection<SystemAdministrator> getAll() {
        return repository.values();
    }
}
