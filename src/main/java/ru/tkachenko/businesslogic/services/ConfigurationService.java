package ru.tkachenko.businesslogic.services;

import lombok.AllArgsConstructor;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.cars.services.ConfigurationBuilder;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailRepository;

import java.util.ArrayList;
import java.util.UUID;

@AllArgsConstructor
public class ConfigurationService {
    final CarConfigurationRepository carConfigurationRepository;
    final CarRepository carRepository;
    final DetailRepository detailRepository;

    public Configuration startConfiguration(UUID carInStockId){
        Configuration configuration = carConfigurationRepository.getById(
                carRepository.getById(carInStockId).getConfigurationId());
        Configuration newConfiguration = configuration.clone();
        carConfigurationRepository.add(newConfiguration);
        return newConfiguration;
    }

    public Configuration addConfiguration(ArrayList<UUID> details){
        ConfigurationBuilder builder = new ConfigurationBuilder();
        for(var i: details){
            builder.withDetail(detailRepository.getById(i));
        }
        Configuration configuration = builder.build();
        carConfigurationRepository.add(configuration);
        return configuration;
    }

    public Configuration addDetailsToConfigutation(UUID configurationId, ArrayList<UUID> details){
        Configuration configuration = carConfigurationRepository.getById(configurationId);
        for (var i : details){
            configuration.addDetail(detailRepository.getById(i));
        }
        return configuration;
    }

}
