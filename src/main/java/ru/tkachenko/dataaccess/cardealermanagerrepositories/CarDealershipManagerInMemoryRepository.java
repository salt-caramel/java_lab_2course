package ru.tkachenko.dataaccess.cardealermanagerrepositories;

import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.dataaccess.MissingDataException;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class CarDealershipManagerInMemoryRepository implements CarDealershipManagerRepository{

    private HashMap<UUID, CarDealershipManager> repository = new HashMap<>();

    @Override
    public Collection<CarDealershipManager> getValues() {
        return repository.values();
    }

    @Override
    public CarDealershipManager getValueById(UUID id) {
        if (!repository.containsKey(id)) throw new MissingDataException("данных по данному менеджеру автосалона не найдено");
        return repository.get(id);
    }

    @Override
    public void deleteById(UUID managerId) {
        repository.remove(managerId);
    }

    @Override
    public void add(CarDealershipManager manager) {
        repository.put(manager.getManagerId(), manager);
    }
}
