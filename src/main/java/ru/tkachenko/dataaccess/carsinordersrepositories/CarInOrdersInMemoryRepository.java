package ru.tkachenko.dataaccess.carsinordersrepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;

public class CarInOrdersInMemoryRepository implements CarInOrdersRepository{
    private HashMap<UUID, Car> repository = new HashMap<>();

    @Override
    public Car getById(UUID carId) {
        if (!repository.containsKey(carId)) throw new EntiyNotFoundException("данных по данному автомобилю не найдено");
        return repository.get(carId);
    }

    @Override
    public void deleteById(UUID carId) {
        repository.remove(carId);
    }

    @Override
    public Collection<Car> getAll() {
        return repository.values();
    }

    @Override
    public void update(Car newCar) {
        if (newCar == null) throw new IllegalArgumentException("машина не может быть полем null");
        if (!repository.containsKey(newCar.getCarID())) throw new EntiyNotFoundException("данных по данному автомобилю не найдено");
        repository.put(newCar.getCarID(), newCar);
    }

    @Override
    public void add(Car car) {
        if (car == null) throw new IllegalArgumentException("машина не может быть полем null");
        repository.put(car.getCarID(), car);
    }
}
