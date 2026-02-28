package ru.tkachenko.dataaccess.cartottestdriverepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;

import java.util.Collection;
import java.util.UUID;

public interface CarToTestDriveRepository {
    void add(UUID car);
    void delete(UUID carId);
    Collection<UUID> getAll();
}
