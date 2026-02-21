package ru.tkachenko.businesslogic.services;

import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;
import ru.tkachenko.businesslogic.domain.spareparts.entities.SparePart;
import ru.tkachenko.businesslogic.domain.spareparts.models.SparePartType;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.sparepartrepositories.SparePartRepository;

import java.util.UUID;

public class ConfigurationService {
    final CarConfigurationRepository carConfigurationRepository;
    final CarRepository carRepository;
    final SparePartRepository sparePartRepository;

    public ConfigurationService(CarConfigurationRepository carConfigurationRepository, CarRepository carRepository,
                                 SparePartRepository sparePartRepository){
        this.carConfigurationRepository = carConfigurationRepository;
        this.carRepository = carRepository;
        this.sparePartRepository = sparePartRepository;
    }

    public Configuration startConfiguration(UUID carInStockId) throws CloneNotSupportedException {
        Configuration configuration = carConfigurationRepository.getConfigurationById(
                carRepository.getCarById(carInStockId).getConfigurationId());
        Configuration newConfiguration = configuration.clone();;
        carConfigurationRepository.add(newConfiguration);
        return newConfiguration;
    }

    public Configuration addSparePartToConfiguration(UUID carInStockId, UUID configurationId, UUID sparePartId) throws DomainValidationException {
        if (!modelIsCompetableToSparePart(carInStockId, sparePartId)){
            String brand = carRepository.getCarById(carInStockId).getBrand();
            String model = carRepository.getCarById(carInStockId).getModel();
            SparePartType sparePartType = sparePartRepository.getById(sparePartId).getType();
            switch (sparePartType) {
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
        SparePartType sparePartType = sparePartRepository.getById(sparePartId).getType();
        switch (sparePartType) {
            case INTERTIOR -> {
                configuration.setInteriorOfTheSalonId(sparePartId);
            }
            case RUDDER -> {
                configuration.setRudderId(sparePartId);
            }
            case TRANSMISSION -> {
                configuration.setTransmissionId(sparePartId);
            }
            case WHEELS -> {
                configuration.setWheelsId(sparePartId);
            }
        }
        return configuration;
    }

    private Boolean modelIsCompetableToSparePart(UUID carInStockId, UUID sparePartId){
        String brand = carRepository.getCarById(carInStockId).getBrand();
        String model = carRepository.getCarById(carInStockId).getModel();
        SparePart sparePart = sparePartRepository.getById(sparePartId);
        if (!sparePart.getSupportedModels().containsKey(brand)) return false;
        if (!sparePart.getSupportedModels().get(brand).contains(model)) return false;
        return true;
    }
}
