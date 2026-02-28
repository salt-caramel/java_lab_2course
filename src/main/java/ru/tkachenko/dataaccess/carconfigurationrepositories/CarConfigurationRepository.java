package ru.tkachenko.dataaccess.carconfigurationrepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;

import java.util.Collection;
import java.util.UUID;

public interface CarConfigurationRepository  {
    void add(Configuration configuration);
    Configuration getById(UUID configurationId);
    void deleteById(UUID configurationId);
    void update(Configuration newConfiguration);
    Collection<Configuration> getAll();
}
