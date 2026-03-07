package ru.tkachenko.dataaccess.carsinordersrepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;

import java.util.Collection;
import java.util.UUID;

public interface CarInOrdersRepository {
    void add(Car car);
    Car getById(UUID carId);
    void deleteById(UUID carId);
    Collection<Car> getAll();
    void update(Car newCar);
}
