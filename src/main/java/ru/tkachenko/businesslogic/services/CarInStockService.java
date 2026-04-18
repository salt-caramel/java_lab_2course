package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.EngineCapacity;
import ru.tkachenko.businesslogic.domain.cars.models.EnginePower;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.configurations.entities.CarConfiguration;
import ru.tkachenko.businesslogic.services.carfilters.CarInStockSpecification;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationEntity;
import ru.tkachenko.dataaccess.repositories.EntityNotFoundException;
import ru.tkachenko.dataaccess.repositories.carconfigurationrepositories.CarConfigurationJpaRepository;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.detailrepositories.DetailJpaRepository;
import ru.tkachenko.dto.car.CarRequestDTO;
import ru.tkachenko.dto.car.CarResponseDTO;
import ru.tkachenko.mapper.car.CarMapper;
import ru.tkachenko.mapper.configuration.ConfigurationMapper;

import java.util.UUID;

@Service
@Transactional
public class CarInStockService {

    final private CarInStockJpaRepository carInStockRepository;
    final private CarConfigurationJpaRepository carConfigurationRepository;

    final private CarMapper carMapper;
    final private ConfigurationMapper configurationMapper;

    @Autowired
    public CarInStockService(CarInStockJpaRepository carInStockRepository,
                             CarConfigurationJpaRepository carConfigurationRepository,
                             CarMapper carMapper,
                             ConfigurationMapper configurationMapper){
        this.carInStockRepository = carInStockRepository;
        this.carConfigurationRepository = carConfigurationRepository;
        this.carMapper = carMapper;
        this.configurationMapper = configurationMapper;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_ADMIN', 'USER')")
    public CarResponseDTO viewCar(UUID carId){
        CarInStockEntity carEntity = carInStockRepository.findById(carId)
                .orElseThrow(()->new EntityNotFoundException("нет машины с таким айди в наличии"));
        Car car = carMapper.toDomain(carEntity);
        return carMapper.toResponse(car);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_ADMIN', 'USER')")
    public Page<CarResponseDTO> viewCars(Pageable pageable){
        return carInStockRepository.findAll(pageable)
                .map(carMapper::toDomain).map(carMapper::toResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_ADMIN', 'USER')")
    public Page<CarResponseDTO> searchCars(FilterContext context, Pageable pageable){

        Specification<CarInStockEntity> specification = Specification.unrestricted();

        if (context.priceFrom() != null) specification =
                specification.and(CarInStockSpecification.hasPriceFrom(context.priceFrom()));
        if (context.priceTo() != null ) specification =
                specification.and(CarInStockSpecification.hasPriceTo(context.priceTo()));
        if (context.brand() != null) specification =
                specification.and(CarInStockSpecification.hasBrand(context.brand()));

        if (context.brand() != null && context.model() != null) specification =
                specification.and(CarInStockSpecification.hasModel(context.model()));

        if (context.bodywork() != null) specification =
                specification.and(CarInStockSpecification.hasBodywork(context.bodywork()));

        if (context.fuelType() != null) specification =
                specification.and(CarInStockSpecification.hasFuelType(context.fuelType()));

        if (context.enginePower() != 0) specification =
                specification.and(CarInStockSpecification.hasEnginePower(context.enginePower()));

        if (context.engineCapacity() != 0) specification =
                specification.and(CarInStockSpecification.hasEngineCapacity(context.engineCapacity()));

        if (context.gearShiftBox() != null) specification =
                specification.and(CarInStockSpecification.hasGearShiftBox(context.gearShiftBox()));

        if (context.vehicleDriver() != null) specification =
                specification.and(CarInStockSpecification.hasVehicleDrive(context.vehicleDriver()));

        if (context.color() != null) specification =
                specification.and(CarInStockSpecification.hasColor(context.color()));

        if (context.detailVariant() != null) specification =
                specification.and(CarInStockSpecification.hasDetailVariant(context.detailVariant()));

        return carInStockRepository.findAll(specification, pageable)
                .map(carMapper::toDomain).map(carMapper::toResponse);

    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public CarResponseDTO add(CarRequestDTO carRequestDTO){
        ConfigurationEntity baseConfigurationEntity = carConfigurationRepository.findById(carRequestDTO.getBaseConfigurationId())
                .orElseThrow(()->new EntityNotFoundException("нет конфигурации с таким айди"));
        CarConfiguration baseConfiguration = configurationMapper.toDomain(baseConfigurationEntity);
        ConfigurationEntity configurationEntity = carConfigurationRepository.findById(carRequestDTO.getConfigurationId())
                .orElseThrow(()->new EntityNotFoundException("нет конфигурации с таким айди"));
        CarConfiguration configuration = configurationMapper.toDomain(configurationEntity);
        Car car = Car.builder()
                .price(new Price(carRequestDTO.getPrice()))
                .brand(carRequestDTO.getBrand())
                .model(carRequestDTO.getModel())
                .bodywork(carRequestDTO.getBodywork())
                .fuelType(carRequestDTO.getFuelType())
                .enginePower(new EnginePower(carRequestDTO.getEnginePower()))
                .engineCapacity(new EngineCapacity(carRequestDTO.getEngineCapacity()))
                .gearShiftBox(carRequestDTO.getGearShiftBox())
                .vehicleDrive(carRequestDTO.getVehicleDrive())
                .color(carRequestDTO.getColor())
                .otherBaseConfiguration(baseConfiguration)
                .otherConfiguration(configuration)
                .build();

        CarInStockEntity carInStockEntity = carMapper.toCarInStock(car);
        carInStockEntity = carInStockRepository.save(carInStockEntity);
        car = carMapper.toDomain(carInStockEntity);

        return carMapper.toResponse(car);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public void deleteCarInStock(UUID id){
        carInStockRepository.deleteById(id);
    }

}
