package ru.tkachenko.dataaccess.carrepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface CarRepository {

    Car getCarById(UUID id);

    Collection<Car> getCars();

    void add(Car car);
}
