package ru.tkachenko.dataaccess.cartottestdriverepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;

import java.util.UUID;

public interface CarToTestDriveRepository {
    void add(Car car);
    void deleteById(UUID carId);
    Car getById(UUID carId);
}
