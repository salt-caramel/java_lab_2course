package ru.tkachenko.dataaccess.cartottestdriverepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.*;

public class CarToTestDriveInMemoryRepository implements CarToTestDriveRepository{

    private ArrayList<UUID> repository = new ArrayList<>();


    @Override
    public void add(UUID carId) {
        repository.add(carId);
    }

    @Override
    public void delete(UUID carId) {
        repository.remove(carId);
    }

    @Override
    public Collection<UUID> getAll() {
        return repository;
    }
}
