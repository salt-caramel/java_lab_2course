package ru.tkachenko.dataaccess.carconfigurationrepositories;

import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.dataaccess.MissingDataException;

import java.util.HashMap;
import java.util.UUID;

public class CarConfigurationInMemoryRepository implements CarConfigurationRepository{

    private HashMap<UUID, Configuration> repository = new HashMap<>();

    @Override
    public Configuration getConfigurationById(UUID id) {
        if (!repository.containsKey(id)) throw new MissingDataException("данных по данной конфигурации не найдено");
        return repository.get(id);
    }

    @Override
    public void deleteById(UUID configurationId) {
        repository.remove(configurationId);
    }

    @Override
    public void add(Configuration configuration) {
        repository.put(configuration.getConfigurationId(), configuration);
    }
}
