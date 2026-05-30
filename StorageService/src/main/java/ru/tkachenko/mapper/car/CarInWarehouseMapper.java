package ru.tkachenko.mapper.car;

import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;
import ru.tkachenko.businesslogic.messaging.events.carsinstock.CarInStockDeleteEvent;
import ru.tkachenko.businesslogic.messaging.events.carsinstock.CarInStockAddEvent;
import ru.tkachenko.businesslogic.proto.generatedfiles.*;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.components.EngineCapacityEntity;
import ru.tkachenko.dataaccess.entities.components.EnginePowerEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dto.car.CarInWarehouseResponseDTO;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;

import java.util.*;

@Component
public class CarInWarehouseMapper {
    final private ModelMapper carMapper;

    final private ConfigurationInWarehouseMapper configurationMapper;

    @Autowired
    public CarInWarehouseMapper(ConfigurationInWarehouseMapper configurationMapper,
                                ConverterFromConfigurationToConfigurationEntity configurationFromDomainToEntity,
                                ConverterFromConfigurationToResponseConfiguration converterConfigurationFromDomainToResponse){
        this.configurationMapper = configurationMapper;

        carMapper = new ModelMapper();
        carMapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        TypeMap<CarInWarehouse, CarInStockInWarehouseEntity> propertyMapper1 = carMapper.emptyTypeMap(CarInWarehouse.class, CarInStockInWarehouseEntity.class);

        propertyMapper1.addMappings(carMapper->{
            carMapper.map(src->new PriceEntity(src.getPrice().getValue()), CarInStockInWarehouseEntity::setPrice);
            carMapper.map(src-> new EnginePowerEntity(src.getEnginePower().getValue()), CarInStockInWarehouseEntity::setEnginePower);
            carMapper.map(src-> new EngineCapacityEntity(src.getEngineCapacity().getValue()), CarInStockInWarehouseEntity::setEngineCapacity);
            carMapper.using(configurationFromDomainToEntity).map(CarInWarehouse::getBaseConfiguration, CarInStockInWarehouseEntity::setBaseConfiguration);
        });

        propertyMapper1.implicitMappings();

        Converter<Price, PriceEntity> priceConv = src -> src.getSource() == null ? null : new PriceEntity(src.getSource().getValue());
        Converter<EnginePower, EnginePowerEntity> enginePowerConv = src -> src.getSource() == null ? null : new EnginePowerEntity(src.getSource().getValue());
        Converter<EngineCapacity, EngineCapacityEntity> engineCapacityConv = src -> src.getSource() == null ? null : new EngineCapacityEntity(src.getSource().getValue());

        TypeMap<CarInWarehouse, CarInWarehouseResponseDTO> propertyMapper2 = carMapper.emptyTypeMap(CarInWarehouse.class, CarInWarehouseResponseDTO.class);

        propertyMapper2.addMappings(carMapper->{
            carMapper.map(src->src.getPrice().getValue(), CarInWarehouseResponseDTO::setPrice);
            carMapper.map(src->src.getEnginePower().getValue(), CarInWarehouseResponseDTO::setEnginePower);
            carMapper.map(src->src.getEngineCapacity().getValue(), CarInWarehouseResponseDTO::setEngineCapacity);
            carMapper.using(converterConfigurationFromDomainToResponse).map(CarInWarehouse::getBaseConfiguration, CarInWarehouseResponseDTO::setBaseConfigurationDto);
        });

        propertyMapper2.implicitMappings();

        TypeMap<CarInWarehouse, CarInStockAddEvent> propertyMapper3 = carMapper.emptyTypeMap(CarInWarehouse.class, CarInStockAddEvent.class);

        propertyMapper3.addMappings(carMapper->{
            carMapper.map(src->src.getPrice().getValue(), CarInStockAddEvent::setPrice);
            carMapper.map(src->src.getEnginePower().getValue(), CarInStockAddEvent::setEnginePower);
            carMapper.map(src->src.getEngineCapacity().getValue(), CarInStockAddEvent::setEngineCapacity);
            carMapper.map(src->src.getBaseConfiguration().getId(), CarInStockAddEvent::setBaseConfigurationId);
        });

        propertyMapper3.implicitMappings();

    }

    public CarInStockInWarehouseEntity toEntity(CarInWarehouse car){
        CarInStockInWarehouseEntity result = carMapper.map(car, CarInStockInWarehouseEntity.class);
        result.setPrice(new PriceEntity(car.getPrice().getValue()));
        result.setEnginePower(new EnginePowerEntity(car.getEnginePower().getValue()));
        result.setEngineCapacity(new EngineCapacityEntity(car.getEngineCapacity().getValue()));
        return result;
    }

    public CarInWarehouse toDomain(CarInStockInWarehouseEntity carInStockInWarehouseEntity){
        CarInWarehouse car = CarInWarehouse.builder()
                .id(carInStockInWarehouseEntity.getId())
                .price(new Price(carInStockInWarehouseEntity.getPrice().getValue()))
                .brand(carInStockInWarehouseEntity.getBrand())
                .model(carInStockInWarehouseEntity.getModel())
                .bodywork(carInStockInWarehouseEntity.getBodywork())
                .fuelType(carInStockInWarehouseEntity.getFuelType())
                .enginePower(new EnginePower(carInStockInWarehouseEntity.getEnginePower().getValue()))
                .engineCapacity(new EngineCapacity(carInStockInWarehouseEntity.getEngineCapacity().getValue()))
                .gearShiftBox(carInStockInWarehouseEntity.getGearShiftBox())
                .vehicleDrive(carInStockInWarehouseEntity.getVehicleDrive())
                .color(carInStockInWarehouseEntity.getColor())
                .baseConfiguration(configurationMapper.toDomain(carInStockInWarehouseEntity.getBaseConfiguration()))
                .remains(carInStockInWarehouseEntity.getRemains())
                .reserve(carInStockInWarehouseEntity.getReserve())
                .build();
        return car;
    }

    public CarInWarehouseResponseDTO toResponse(CarInWarehouse car){
        return carMapper.map(car, CarInWarehouseResponseDTO.class);
    }

    public CarInStockAddEvent toAddEvent(CarInWarehouse car){
        return carMapper.map(car, CarInStockAddEvent.class);
    }

    public CarInStockDeleteEvent toDeleteEvent(UUID id){
        return new CarInStockDeleteEvent(id);
    }

    public CarResponse toGrpcResponse(CarInWarehouse car){

        ConfigurationInWarehouse configuration = car.getBaseConfiguration();

        Collection<DetailInWarehouse> detailsFromRequest = car.getBaseConfiguration().getDetails().values();

        List<Detail> detailsToResponse = new ArrayList<>();

        for (DetailInWarehouse detailFromRequest: detailsFromRequest){

            Map<String, Models> supportedModels = new HashMap<>();

            for ( String brand: detailFromRequest.getSupportedModels().keySet()){
                Models models = Models.newBuilder()
                        .addAllModel(detailFromRequest.getSupportedModels().get(brand))
                        .build();
                supportedModels.put(brand, models);
            }

            Detail detail = Detail.newBuilder()
                    .setId(detailFromRequest.getId().toString())
                    .setVariant(detailFromRequest.getVariant())
                    .setPrice(detailFromRequest.getPrice().toString())
                    .setDiscriminatorValue(car.getClass().getSimpleName())
                    .putAllSupportedModels(supportedModels)
                    .build();

            detailsToResponse.add(detail);
        }

        ConfigurationResponse configurationResponse = ConfigurationResponse.newBuilder()
                        .setId(configuration.getId().toString())
                        .addAllDetails(detailsToResponse)
                        .build();

        CarResponse carResponse = CarResponse.newBuilder()
                .setId(car.getId().toString())
                .setPrice(car.getPrice().getValue().toString())
                .setBrand(car.getBrand())
                .setModel(car.getModel())
                .setBodywork(car.getBodywork())
                .setFuelType(car.getFuelType())
                .setEnginePower(car.getEnginePower().getValue())
                .setEngineCapacity(car.getEngineCapacity().getValue())
                .setGearShiftBox(car.getGearShiftBox())
                .setVehicleDrive(car.getVehicleDrive())
                .setColor(car.getColor())
                .setConfiguration(configurationResponse)
                .build();

        return carResponse;

    }

    public CarsResponse listToGrpcResponse(List<CarResponse> list){
        return CarsResponse.newBuilder().addAllCars(list).build();
    }

}
