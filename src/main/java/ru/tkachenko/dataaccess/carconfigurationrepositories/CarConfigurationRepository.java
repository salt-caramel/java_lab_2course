package ru.tkachenko.dataaccess.carconfigurationrepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;

import java.util.UUID;

public interface CarConfigurationRepository {
    Configuration getConfigurationById(UUID id);

    void add(Configuration configuration);
}
