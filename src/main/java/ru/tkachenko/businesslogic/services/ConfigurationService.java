package ru.tkachenko.businesslogic.services;

import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.businesslogic.domain.details.models.DetailType;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailRepository;

import java.util.UUID;

public class ConfigurationService {
    final CarConfigurationRepository carConfigurationRepository;
    final CarRepository carRepository;
    final DetailRepository detailRepository;

    public ConfigurationService(CarConfigurationRepository carConfigurationRepository, CarRepository carRepository,
                                 DetailRepository detailRepository){
        this.carConfigurationRepository = carConfigurationRepository;
        this.carRepository = carRepository;
        this.detailRepository = detailRepository;
    }

    public Configuration startConfiguration(UUID carInStockId) throws CloneNotSupportedException {
        Configuration configuration = carConfigurationRepository.getConfigurationById(
                carRepository.getCarById(carInStockId).getConfigurationId());
        Configuration newConfiguration = configuration.clone();;
        carConfigurationRepository.add(newConfiguration);
        return newConfiguration;
    }

    public Configuration addDetailToConfiguration(UUID carInStockId, UUID configurationId, UUID detailId) throws DomainValidationException {
        if (!modelIsCompetableToDetail(carInStockId, detailId)){
            String brand = carRepository.getCarById(carInStockId).getBrand();
            String model = carRepository.getCarById(carInStockId).getModel();
            DetailType detailType = detailRepository.getById(detailId).getType();
            switch (detailType) {
                case INTERTIOR -> {
                    throw new DomainValidationException("Выбранный интерьер не доступен для модели "+ brand + " " + model);
                }
                case RUDDER -> {
                    throw new DomainValidationException("Выбранный руль не доступен для модели "+ brand + " " + model);
                }
                case TRANSMISSION -> {
                    throw new DomainValidationException("Выбранная трансмиссия не доступна для модели "+ brand + " " + model);
                }
                case WHEELS -> {
                    throw new DomainValidationException("Выбранные колёса не доступны для модели "+ brand + " " + model);
                }
            }
        }
        Configuration configuration = carConfigurationRepository.getConfigurationById(configurationId);
        DetailType detailType = detailRepository.getById(detailId).getType();
        switch (detailType) {
            case INTERTIOR -> {
                configuration.setInteriorOfTheSalonId(detailId);
            }
            case RUDDER -> {
                configuration.setRudderId(detailId);
            }
            case TRANSMISSION -> {
                configuration.setTransmissionId(detailId);
            }
            case WHEELS -> {
                configuration.setWheelsId(detailId);
            }
        }
        return configuration;
    }

    private Boolean modelIsCompetableToDetail(UUID carInStockId, UUID detailId){
        String brand = carRepository.getCarById(carInStockId).getBrand();
        String model = carRepository.getCarById(carInStockId).getModel();
        Detail detail = detailRepository.getById(detailId);
        if (!detail.getSupportedModels().containsKey(brand)) return false;
        if (!detail.getSupportedModels().get(brand).contains(model)) return false;
        return true;
    }
}
