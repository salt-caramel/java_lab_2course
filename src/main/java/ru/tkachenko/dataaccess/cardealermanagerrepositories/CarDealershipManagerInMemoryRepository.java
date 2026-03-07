package ru.tkachenko.dataaccess.cardealermanagerrepositories;

import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;

public class CarDealershipManagerInMemoryRepository implements CarDealershipManagerRepository{

    private HashMap<UUID, CarDealershipManager> repository = new HashMap<>();

    @Override
    public Collection<CarDealershipManager> getAll() {
        return repository.values();
    }

    @Override
    public void update(CarDealershipManager newManager) {
        if (newManager == null) throw new IllegalArgumentException("менеджер автосалона не может быть полем null");
        if (!repository.containsKey(newManager.getManagerId())) throw new EntiyNotFoundException("данных по данному менеджеру автосалона не найдено");
        repository.put(newManager.getManagerId(), newManager);
    }

    @Override
    public CarDealershipManager getById(UUID id) {
        if (!repository.containsKey(id)) throw new EntiyNotFoundException("данных по данному менеджеру автосалона не найдено");
        return repository.get(id);
    }

    @Override
    public void deleteById(UUID managerId) {
        repository.remove(managerId);
    }

    @Override
    public void add(CarDealershipManager manager) {
        if (manager == null) throw new IllegalArgumentException("менедежр автосалона не может быть полем null");
        repository.put(manager.getManagerId(), manager);
    }
}
