package ru.tkachenko.dataaccess.carconfigurationrepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class CarConfigurationInMemoryRepository implements CarConfigurationRepository{

    private HashMap<UUID, Configuration> repository = new HashMap<>();

    @Override
    public Configuration getById(UUID id) {
        if (!repository.containsKey(id)) throw new EntiyNotFoundException("данных по данной конфигурации не найдено");
        return repository.get(id);
    }

    @Override
    public void deleteById(UUID configurationId) {
        repository.remove(configurationId);
    }

    @Override
    public void update(Configuration newConfiguration) {
        if (newConfiguration == null) throw new IllegalArgumentException("конфигурация не может быть полем null");
        if (!repository.containsKey(newConfiguration.getConfigurationId())) throw new EntiyNotFoundException("данных по данной конфигурации не найдено");
        repository.put(newConfiguration.getConfigurationId(), newConfiguration);
    }

    @Override
    public Collection<Configuration> getAll() {
        return repository.values();
    }

    @Override
    public void add(Configuration configuration) {
        if (configuration == null) throw new IllegalArgumentException("конфигурация не может быть полем null");
        repository.put(configuration.getConfigurationId(), configuration);
    }
}
