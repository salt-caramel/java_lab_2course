package ru.tkachenko.dataaccess.carconfigurationrepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;

import java.util.UUID;

public interface CarConfigurationRepository {
    void add(Configuration configuration);
    Configuration getConfigurationById(UUID configurationId);
    void deleteById(UUID configurationId);
}
