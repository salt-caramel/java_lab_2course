package ru.tkachenko.dataaccess.cartottestdriverepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;

import java.util.HashMap;
import java.util.UUID;

public class CarToTestDriveInMemoryRepository implements CarToTestDriveRepository{

    private HashMap<UUID, Car> repository = new HashMap<>();

    @Override
    public void add(Car car) {
        repository.put(car.getCarID(), car);
    }

    @Override
    public void deleteById(UUID carId) {
        repository.remove(carId);
    }

    @Override
    public Car getById(UUID carId) {
        return repository.get(carId);
    }
}
