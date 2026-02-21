package ru.tkachenko.dataaccess.carrepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.dataaccess.MissingDataException;

import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;

public class CarInMemoryRepository implements CarRepository {

    private HashMap<UUID, Car> repository = new HashMap<>();

    @Override
    public Car getCarById(UUID id) {
        if (!repository.containsKey(id)) throw new MissingDataException("данных по данному автомобилю не найдено");
        return repository.get(id);
    }

    @Override
    public Collection<Car> getCars() {
        return repository.values();
    }

    @Override
    public void add(Car car) {
        repository.put(car.getCarID(), car);
    }
}
