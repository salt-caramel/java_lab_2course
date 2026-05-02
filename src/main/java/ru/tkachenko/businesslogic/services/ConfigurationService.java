package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.configurations.entities.CarConfiguration;
import ru.tkachenko.businesslogic.domain.configurations.services.ConfigurationBuilder;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationEntity;
import ru.tkachenko.dataaccess.entities.details.DetailEntity;
import ru.tkachenko.dataaccess.repositories.EntityNotFoundException;
import ru.tkachenko.dataaccess.repositories.carconfigurationrepositories.CarConfigurationJpaRepository;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.detailrepositories.DetailJpaRepository;
import ru.tkachenko.dto.configuration.ConfigurationRequestDTO;
import ru.tkachenko.dto.configuration.ConfigurationResponseDTO;
import ru.tkachenko.mapper.car.CarMapper;
import ru.tkachenko.mapper.configuration.ConfigurationMapper;
import ru.tkachenko.mapper.detail.DetailMapper;

import java.util.UUID;


@Transactional
@Service
public class ConfigurationService {
    final private CarConfigurationJpaRepository carConfigurationRepository;
    final private CarInStockJpaRepository carRepository;
    final private DetailJpaRepository detailRepository;

    final private CarMapper carMapper;
    final private ConfigurationMapper configurationMapper;
    final private DetailMapper detailMapper;

    @Autowired
    public ConfigurationService(CarConfigurationJpaRepository configurationJpaRepository,
                                CarInStockJpaRepository carRepository,
                                DetailJpaRepository detailRepository,
                                CarMapper carMapper,
                                ConfigurationMapper configurationMapper,
                                DetailMapper detailMapper){
        this.carConfigurationRepository = configurationJpaRepository;
        this.carRepository = carRepository;
        this.detailRepository = detailRepository;
        this.carMapper = carMapper;
        this.configurationMapper = configurationMapper;
        this.detailMapper = detailMapper;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ConfigurationResponseDTO startConfiguration(UUID carInStockId){
        CarInStockEntity carInStockEntity = carRepository.findById(carInStockId)
                .orElseThrow(()-> new EntityNotFoundException("Машины в наличии с таким айди не найдено"));
        Car car = carMapper.toDomain(carInStockEntity);
        CarConfiguration configuration = car.getBaseConfiguration();
        CarConfiguration newConfiguration = configuration.clone();
        ConfigurationEntity configurationEntity = configurationMapper.toEntity(newConfiguration);
        configurationEntity = carConfigurationRepository.save(configurationEntity);
        newConfiguration = configurationMapper.toDomain(configurationEntity);
        return configurationMapper.toResponse(newConfiguration);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ConfigurationResponseDTO save(ConfigurationRequestDTO requestDTO){
        ConfigurationBuilder builder = new ConfigurationBuilder();
        for(UUID detailId: requestDTO.getDetails()){
            DetailEntity entity = detailRepository.findById(detailId)
                    .orElseThrow(()->new EntityNotFoundException("детали с таким айди не найдено"));
            Detail detail = detailMapper.toDomain(entity);
            builder.withDetail(detail);
        }
        CarConfiguration configuration = builder.build();
        ConfigurationEntity configurationEntity = configurationMapper.toEntity(configuration);
        configurationEntity = carConfigurationRepository.save(configurationEntity);
        configuration = configurationMapper.toDomain(configurationEntity);
        return configurationMapper.toResponse(configuration);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ConfigurationResponseDTO addDetailsToConfiguration(ConfigurationRequestDTO requestDTO){
        ConfigurationEntity configurationEntity = carConfigurationRepository.findById(requestDTO.getId())
                .orElseThrow(()->new EntityNotFoundException("конфигурации с таким айди не найдено"));
        CarConfiguration configuration = configurationMapper.toDomain(configurationEntity);
        for (UUID detailId : requestDTO.getDetails()){
            DetailEntity entity = detailRepository.findById(detailId)
                    .orElseThrow(()->new EntityNotFoundException("детали с таким айди не найдено"));
            Detail detail = detailMapper.toDomain(entity);
            configuration.addDetail(detail);
        }
        configurationEntity = configurationMapper.toEntity(configuration);
        configurationEntity = carConfigurationRepository.save(configurationEntity);
        configuration = configurationMapper.toDomain(configurationEntity);
        return configurationMapper.toResponse(configuration);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ConfigurationResponseDTO getByID(UUID configurationID){
        ConfigurationEntity configurationEntity = carConfigurationRepository.findById(configurationID)
                .orElseThrow(()->new EntityNotFoundException("конфигурации с таким айди не найдено"));
        CarConfiguration configuration = configurationMapper.toDomain(configurationEntity);
        return configurationMapper.toResponse(configuration);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public void deleteConfiguration(UUID id){
        carConfigurationRepository.deleteById(id);
    }

}
