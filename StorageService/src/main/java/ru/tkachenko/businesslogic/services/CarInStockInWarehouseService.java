package ru.tkachenko.businesslogic.services;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.IncompatibleComponentException;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.services.OutboxEventService;
import ru.tkachenko.businesslogic.services.carfilters.CarInStockSpecification;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.details.DetailInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInWarehouseJpaRepository;
import ru.tkachenko.dataaccess.repositories.configuration.ConfigurationInWarehouseJpaRepository;
import ru.tkachenko.dto.car.CarInWarehouseRequestDTO;
import ru.tkachenko.dto.car.CarInWarehouseResponseDTO;
import ru.tkachenko.dto.detail.DetailInWarehouseResponseDTO;
import ru.tkachenko.mapper.car.CarInWarehouseMapper;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class CarInStockInWarehouseService {

    final private CarInStockInWarehouseJpaRepository carInStockRepository;
    final private ConfigurationInWarehouseJpaRepository carConfigurationRepository;
    final private OutboxEventService outboxEventService;

    final private CarInWarehouseMapper carInWarehouseMapper;
    final private ConfigurationInWarehouseMapper configurationMapper;

    @Autowired
    public CarInStockInWarehouseService(CarInStockInWarehouseJpaRepository carInStockRepository,
                                        ConfigurationInWarehouseJpaRepository carConfigurationRepository,
                                        CarInWarehouseMapper carInWarehouseMapper,
                                        ConfigurationInWarehouseMapper configurationMapper,
                                        OutboxEventService outboxEventService){
        this.carInStockRepository = carInStockRepository;
        this.carConfigurationRepository = carConfigurationRepository;
        this.carInWarehouseMapper = carInWarehouseMapper;
        this.configurationMapper = configurationMapper;
        this.outboxEventService = outboxEventService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_ADMIN', 'USER')")
    public CarInWarehouseResponseDTO viewCar(UUID carId){
        CarInStockInWarehouseEntity carEntity = carInStockRepository.findById(carId)
                .orElseThrow(()->new EntityNotFoundException("нет машины с таким айди в наличии"));
        CarInWarehouse car = carInWarehouseMapper.toDomain(carEntity);
        return carInWarehouseMapper.toResponse(car);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_ADMIN', 'USER')")
    public Page<CarInWarehouseResponseDTO> viewCars(Pageable pageable){
        return carInStockRepository.findAll(pageable)
                .map(carInWarehouseMapper::toDomain).map(carInWarehouseMapper::toResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_ADMIN', 'USER')")
    public Page<CarInWarehouseResponseDTO> searchCars(FilterContext context, Pageable pageable){

        Specification<CarInStockInWarehouseEntity> specification = Specification.unrestricted();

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
                .map(carInWarehouseMapper::toDomain).map(carInWarehouseMapper::toResponse);

    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public CarInWarehouseResponseDTO add(CarInWarehouseRequestDTO carInWarehouseRequestDTO){
        ConfigurationInWarehouseEntity baseConfigurationEntity = carConfigurationRepository.findById(carInWarehouseRequestDTO.getBaseConfigurationId())
                .orElseThrow(()->new EntityNotFoundException("нет конфигурации с таким айди"));
        ConfigurationInWarehouse baseConfiguration = configurationMapper.toDomain(baseConfigurationEntity);

        checkConfiguration(baseConfiguration, carInWarehouseRequestDTO.getBrand(), carInWarehouseRequestDTO.getModel());

        CarInWarehouse car = CarInWarehouse.builder()
                .price(new Price(carInWarehouseRequestDTO.getPrice()))
                .brand(carInWarehouseRequestDTO.getBrand())
                .model(carInWarehouseRequestDTO.getModel())
                .bodywork(carInWarehouseRequestDTO.getBodywork())
                .fuelType(carInWarehouseRequestDTO.getFuelType())
                .enginePower(new EnginePower(carInWarehouseRequestDTO.getEnginePower()))
                .engineCapacity(new EngineCapacity(carInWarehouseRequestDTO.getEngineCapacity()))
                .gearShiftBox(carInWarehouseRequestDTO.getGearShiftBox())
                .vehicleDrive(carInWarehouseRequestDTO.getVehicleDrive())
                .color(carInWarehouseRequestDTO.getColor())
                .baseConfiguration(baseConfiguration)
                .remains(carInWarehouseRequestDTO.getRemains())
                .reserve(0)
                .build();

        CarInStockInWarehouseEntity carInStockInWarehouseEntity = carInWarehouseMapper.toEntity(car);
        carInStockInWarehouseEntity = carInStockRepository.save(carInStockInWarehouseEntity);
        car = carInWarehouseMapper.toDomain(carInStockInWarehouseEntity);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.CAR_IN_STOCK, EventSubtype.ADD, carInWarehouseMapper.toAddEvent(car));
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие создания машины в наличии на складе сохранено в outbox");
        MDC.clear();

        return carInWarehouseMapper.toResponse(car);
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public void deleteCarInStock(UUID id){
        carInStockRepository.deleteById(id);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.CAR_IN_STOCK, EventSubtype.DELETE, carInWarehouseMapper.toDeleteEvent(id));
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие удаления машины в наличии на складе сохранено в outbox");
        MDC.clear();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public CarInWarehouseResponseDTO addCarsInStockToWarehouse(UUID id, Integer quantity){
        CarInStockInWarehouseEntity oldEntity = carInStockRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("нет машины в наличии с таким айди"));

        CarInWarehouse carInWarehouse = carInWarehouseMapper.toDomain(oldEntity);
        carInWarehouse.addRemains(quantity);
        CarInStockInWarehouseEntity newEntity = carInWarehouseMapper.toEntity(carInWarehouse);
        newEntity.setCreatedAt(oldEntity.getCreatedAt());
        newEntity = carInStockRepository.save(newEntity);
        carInWarehouse = carInWarehouseMapper.toDomain(newEntity);
        return carInWarehouseMapper.toResponse(carInWarehouse);

    }


    private void checkConfiguration(ConfigurationInWarehouse configuration, String brand, String model){
        if(brand == null || model == null){throw new DomainValidationException("без знания бренда или модели автомобиля нельзя назначить конфигурацию");}
        HashMap<Class<? extends DetailInWarehouse>, DetailInWarehouse> details = configuration.getDetails();
        for(Map.Entry<Class<? extends DetailInWarehouse>, DetailInWarehouse> pair: details.entrySet()){
            DetailInWarehouse detail = pair.getValue();
            if(!detail.getSupportedModels().containsKey(brand)){
                throw new IncompatibleComponentException("деталь " + detail.getVariant() +  " не совместима с брендом " + brand);
            }
            if(!detail.getSupportedModels().get(brand).contains(model)){
                throw new IncompatibleComponentException("деталь " + detail.getVariant() +  " не совместима с моделью " + brand + " " + model);
            }
        }
    }

}
