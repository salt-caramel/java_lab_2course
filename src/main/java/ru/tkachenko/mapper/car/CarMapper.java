package ru.tkachenko.mapper.car;

import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.EngineCapacity;
import ru.tkachenko.businesslogic.domain.cars.models.EnginePower;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.entities.components.EngineCapacityEntity;
import ru.tkachenko.dataaccess.entities.components.EnginePowerEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dto.car.CarResponseDTO;
import ru.tkachenko.mapper.configuration.ConfigurationMapper;

@Component
public class CarMapper {
    final private ModelMapper carMapper;

    final private ConfigurationMapper configurationMapper;

    @Autowired
    public CarMapper(ConfigurationMapper configurationMapper,
                     ConverterFromConfigurationToConfigurationEntity configurationFromDomainToEntity,
                     ConverterFromConfigurationToResponseConfiguration converterConfigurationFromDomainToResponse){
        this.configurationMapper = configurationMapper;

        carMapper = new ModelMapper();
        carMapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        TypeMap<Car, CarInStockEntity> propertyMapper1 = carMapper.emptyTypeMap(Car.class, CarInStockEntity.class);

        propertyMapper1.addMappings(carMapper->{
            carMapper.map(src->new PriceEntity(src.getPrice().getValue()), CarInStockEntity::setPrice);
            carMapper.map(src-> new EnginePowerEntity(src.getEnginePower().getValue()), CarInStockEntity::setEnginePower);
            carMapper.map(src-> new EngineCapacityEntity(src.getEngineCapacity().getValue()), CarInStockEntity::setEngineCapacity);
            carMapper.using(configurationFromDomainToEntity).map(Car::getBaseConfiguration, CarInStockEntity::setBaseConfiguration);
            carMapper.using(configurationFromDomainToEntity).map(Car::getConfiguration, CarInStockEntity::setConfiguration);
        });

        propertyMapper1.implicitMappings();

        Converter<Price, PriceEntity> piceConv = src -> src.getSource() == null ? null : new PriceEntity(src.getSource().getValue());
        Converter<EnginePower, EnginePowerEntity> enginePowerConv = src -> src.getSource() == null ? null : new EnginePowerEntity(src.getSource().getValue());
        Converter<EngineCapacity, EngineCapacityEntity> engineCapacityConv = src -> src.getSource() == null ? null : new EngineCapacityEntity(src.getSource().getValue());


        TypeMap<Car, CarInOrderEntity> propertyMapper2 = carMapper.emptyTypeMap(Car.class, CarInOrderEntity.class);

        propertyMapper2.addMappings(carMapper->{

            carMapper.using(piceConv).map(Car::getPrice, CarInOrderEntity::setPrice);
            carMapper.using(enginePowerConv).map(Car::getEnginePower, CarInOrderEntity::setEnginePower);
            carMapper.using(engineCapacityConv).map(Car::getEngineCapacity, CarInOrderEntity::setEngineCapacity);
            carMapper.using(configurationFromDomainToEntity).map(Car::getBaseConfiguration, CarInOrderEntity::setBaseConfiguration);
            carMapper.using(configurationFromDomainToEntity).map(Car::getConfiguration, CarInOrderEntity::setConfiguration);
        });

        propertyMapper2.implicitMappings();


        TypeMap<Car, CarResponseDTO> propertyMapper3 = carMapper.emptyTypeMap(Car.class, CarResponseDTO.class);

        propertyMapper3.addMappings(carMapper->{
            carMapper.map(src->src.getPrice().getValue(), CarResponseDTO::setPrice);
            carMapper.map(src->src.getEnginePower().getValue(), CarResponseDTO::setEnginePower);
            carMapper.map(src->src.getEngineCapacity().getValue(), CarResponseDTO::setEngineCapacity);
            carMapper.using(converterConfigurationFromDomainToResponse).map(Car::getBaseConfiguration, CarResponseDTO::setBaseConfigurationDto);
            carMapper.using(converterConfigurationFromDomainToResponse).map(Car::getConfiguration, CarResponseDTO::setConfigurationDto);
        });

        propertyMapper3.implicitMappings();

    }


    public CarInStockEntity toCarInStock(Car car){
        CarInStockEntity result = carMapper.map(car, CarInStockEntity.class);
        result.setPrice(new PriceEntity(car.getPrice().getValue()));
        result.setEnginePower(new EnginePowerEntity(car.getEnginePower().getValue()));
        result.setEngineCapacity(new EngineCapacityEntity(car.getEngineCapacity().getValue()));
        return result;
    }

    public CarInOrderEntity toCarInOrder(Car car){
        return carMapper.map(car, CarInOrderEntity.class);
    }

    public Car toDomain(CarInStockEntity carInStockEntity){
        Car car = Car.builder()
                .price(new Price(carInStockEntity.getPrice().getValue()))
                .brand(carInStockEntity.getBrand())
                .model(carInStockEntity.getModel())
                .bodywork(carInStockEntity.getBodywork())
                .fuelType(carInStockEntity.getFuelType())
                .enginePower(new EnginePower(carInStockEntity.getEnginePower().getValue()))
                .engineCapacity(new EngineCapacity(carInStockEntity.getEngineCapacity().getValue()))
                .gearShiftBox(carInStockEntity.getGearShiftBox())
                .vehicleDrive(carInStockEntity.getVehicleDrive())
                .color(carInStockEntity.getColor())
                .otherBaseConfiguration(configurationMapper.toDomain(carInStockEntity.getBaseConfiguration()))
                .otherConfiguration(configurationMapper.toDomain(carInStockEntity.getConfiguration()))
                .build();
        car.setId(carInStockEntity.getId());
        return car;
    }

    public Car toDomain(CarInOrderEntity carInOrderEntity){
        Car car = Car.builder()
                .price(new Price(carInOrderEntity.getPrice().getValue()))
                .brand(carInOrderEntity.getBrand())
                .model(carInOrderEntity.getModel())
                .bodywork(carInOrderEntity.getBodywork())
                .fuelType(carInOrderEntity.getFuelType())
                .enginePower(new EnginePower(carInOrderEntity.getEnginePower().getValue()))
                .engineCapacity(new EngineCapacity(carInOrderEntity.getEngineCapacity().getValue()))
                .gearShiftBox(carInOrderEntity.getGearShiftBox())
                .vehicleDrive(carInOrderEntity.getVehicleDrive())
                .color(carInOrderEntity.getColor())
                .otherBaseConfiguration(configurationMapper.toDomain(carInOrderEntity.getBaseConfiguration()))
                .otherConfiguration(configurationMapper.toDomain(carInOrderEntity.getConfiguration()))
                .build();
        car.setId(carInOrderEntity.getId());
        return car;
    }

    public CarResponseDTO toResponse(Car car){
        return carMapper.map(car, CarResponseDTO.class);
    }


}
