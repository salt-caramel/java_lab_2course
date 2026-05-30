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
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;
import ru.tkachenko.businesslogic.proto.generatedfiles.CarResponse;
import ru.tkachenko.businesslogic.proto.generatedfiles.ConfigurationResponse;
import ru.tkachenko.businesslogic.proto.generatedfiles.Detail;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderInOrderEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;
import ru.tkachenko.dataaccess.entities.components.EngineCapacityEntity;
import ru.tkachenko.dataaccess.entities.components.EnginePowerEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dto.car.CarResponseInOrderDTO;
import ru.tkachenko.dto.configuration.ConfigurationInOrderResponseDTO;
import ru.tkachenko.mapper.configuration.ConfigurationInOrderMapper;

import java.math.BigDecimal;
import java.util.*;

@Component
public class CarInOrderMapper {
    final private ModelMapper carMapper;

    final private ConfigurationInOrderMapper configurationMapper;

    @Autowired
    public CarInOrderMapper(ConfigurationInOrderMapper configurationMapper,
                            ConverterFromConfigurationToConfigurationEntity configurationFromDomainToEntity,
                            ConverterFromConfigurationToResponseConfiguration converterConfigurationFromDomainToResponse){
        this.configurationMapper = configurationMapper;

        carMapper = new ModelMapper();
        carMapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        TypeMap<CarInOrder, CarInStockInOrderEntity> propertyMapper1 = carMapper.emptyTypeMap(CarInOrder.class, CarInStockInOrderEntity.class);

        propertyMapper1.addMappings(carMapper->{
            carMapper.map(src->new PriceEntity(src.getPrice().getValue()), CarInStockInOrderEntity::setPrice);
            carMapper.map(src-> new EnginePowerEntity(src.getEnginePower().getValue()), CarInStockInOrderEntity::setEnginePower);
            carMapper.map(src-> new EngineCapacityEntity(src.getEngineCapacity().getValue()), CarInStockInOrderEntity::setEngineCapacity);
            carMapper.using(configurationFromDomainToEntity).map(CarInOrder::getBaseConfiguration, CarInStockInOrderEntity::setBaseConfiguration);
            carMapper.using(configurationFromDomainToEntity).map(CarInOrder::getConfiguration, CarInStockInOrderEntity::setConfiguration);
        });

        propertyMapper1.implicitMappings();

        Converter<Price, PriceEntity> piceConv = src -> src.getSource() == null ? null : new PriceEntity(src.getSource().getValue());
        Converter<EnginePower, EnginePowerEntity> enginePowerConv = src -> src.getSource() == null ? null : new EnginePowerEntity(src.getSource().getValue());
        Converter<EngineCapacity, EngineCapacityEntity> engineCapacityConv = src -> src.getSource() == null ? null : new EngineCapacityEntity(src.getSource().getValue());


        TypeMap<CarInOrder, CarInOrderInOrderEntity> propertyMapper2 = carMapper.emptyTypeMap(CarInOrder.class, CarInOrderInOrderEntity.class);

        propertyMapper2.addMappings(carMapper->{

            carMapper.using(piceConv).map(CarInOrder::getPrice, CarInOrderInOrderEntity::setPrice);
            carMapper.using(enginePowerConv).map(CarInOrder::getEnginePower, CarInOrderInOrderEntity::setEnginePower);
            carMapper.using(engineCapacityConv).map(CarInOrder::getEngineCapacity, CarInOrderInOrderEntity::setEngineCapacity);
            carMapper.using(configurationFromDomainToEntity).map(CarInOrder::getBaseConfiguration, CarInOrderInOrderEntity::setBaseConfiguration);
            carMapper.using(configurationFromDomainToEntity).map(CarInOrder::getConfiguration, CarInOrderInOrderEntity::setConfiguration);
        });

        propertyMapper2.implicitMappings();


        TypeMap<CarInOrder, CarResponseInOrderDTO> propertyMapper3 = carMapper.emptyTypeMap(CarInOrder.class, CarResponseInOrderDTO.class);

        propertyMapper3.addMappings(carMapper->{
            carMapper.map(src->src.getPrice().getValue(), CarResponseInOrderDTO::setPrice);
            carMapper.map(src->src.getEnginePower().getValue(), CarResponseInOrderDTO::setEnginePower);
            carMapper.map(src->src.getEngineCapacity().getValue(), CarResponseInOrderDTO::setEngineCapacity);
            carMapper.using(converterConfigurationFromDomainToResponse).map(CarInOrder::getBaseConfiguration, CarResponseInOrderDTO::setBaseConfigurationDto);
            carMapper.using(converterConfigurationFromDomainToResponse).map(CarInOrder::getConfiguration, CarResponseInOrderDTO::setConfigurationDto);
        });

        propertyMapper3.implicitMappings();

    }


    public CarInStockInOrderEntity toCarInStock(CarInOrder car){
        CarInStockInOrderEntity result = carMapper.map(car, CarInStockInOrderEntity.class);
        result.setPrice(new PriceEntity(car.getPrice().getValue()));
        result.setEnginePower(new EnginePowerEntity(car.getEnginePower().getValue()));
        result.setEngineCapacity(new EngineCapacityEntity(car.getEngineCapacity().getValue()));
        return result;
    }

    public CarInOrderInOrderEntity toCarInOrder(CarInOrder car){
        return carMapper.map(car, CarInOrderInOrderEntity.class);
    }

    public CarInOrder toDomain(CarInStockInOrderEntity carInStockInOrderEntity){
        CarInOrder car = CarInOrder.builder()
                .id(carInStockInOrderEntity.getId())
                .price(new Price(carInStockInOrderEntity.getPrice().getValue()))
                .brand(carInStockInOrderEntity.getBrand())
                .model(carInStockInOrderEntity.getModel())
                .bodywork(carInStockInOrderEntity.getBodywork())
                .fuelType(carInStockInOrderEntity.getFuelType())
                .enginePower(new EnginePower(carInStockInOrderEntity.getEnginePower().getValue()))
                .engineCapacity(new EngineCapacity(carInStockInOrderEntity.getEngineCapacity().getValue()))
                .gearShiftBox(carInStockInOrderEntity.getGearShiftBox())
                .vehicleDrive(carInStockInOrderEntity.getVehicleDrive())
                .color(carInStockInOrderEntity.getColor())
                .otherBaseConfiguration(configurationMapper.toDomain(carInStockInOrderEntity.getBaseConfiguration()))
                .otherConfiguration(configurationMapper.toDomain(carInStockInOrderEntity.getConfiguration()))
                .build();
        car.setId(carInStockInOrderEntity.getId());
        return car;
    }

    public CarInOrder toDomain(CarInOrderInOrderEntity carInOrderInOrderEntity){
        CarInOrder car = CarInOrder.builder()
                .id(carInOrderInOrderEntity.getId())
                .price(new Price(carInOrderInOrderEntity.getPrice().getValue()))
                .brand(carInOrderInOrderEntity.getBrand())
                .model(carInOrderInOrderEntity.getModel())
                .bodywork(carInOrderInOrderEntity.getBodywork())
                .fuelType(carInOrderInOrderEntity.getFuelType())
                .enginePower(new EnginePower(carInOrderInOrderEntity.getEnginePower().getValue()))
                .engineCapacity(new EngineCapacity(carInOrderInOrderEntity.getEngineCapacity().getValue()))
                .gearShiftBox(carInOrderInOrderEntity.getGearShiftBox())
                .vehicleDrive(carInOrderInOrderEntity.getVehicleDrive())
                .color(carInOrderInOrderEntity.getColor())
                .otherBaseConfiguration(configurationMapper.toDomain(carInOrderInOrderEntity.getBaseConfiguration()))
                .otherConfiguration(configurationMapper.toDomain(carInOrderInOrderEntity.getConfiguration()))
                .build();
        car.setId(carInOrderInOrderEntity.getId());
        return car;
    }

    public CarResponseInOrderDTO toResponse(CarInOrder car){
        return carMapper.map(car, CarResponseInOrderDTO.class);
    }

    public CarResponseInOrderDTO toResponse(CarResponse carResponse){

        ConfigurationResponse grpcConfigurationResponse = carResponse.getConfiguration();

        Collection<Detail> grpcDetails = grpcConfigurationResponse.getDetailsList();

        ArrayList<UUID> detailIds = new ArrayList<>();

        for (Detail grpcDetail : grpcDetails){
            detailIds.add(UUID.fromString(grpcDetail.getId()));
        }

        ConfigurationInOrderResponseDTO configurationInOrderResponseDTO = ConfigurationInOrderResponseDTO
                .builder()
                .id(UUID.fromString(grpcConfigurationResponse.getId()))
                .isDefault(true)
                .details(detailIds)
                .build();

        return CarResponseInOrderDTO
                .builder()
                .id(UUID.fromString(carResponse.getId()))
                .price(new BigDecimal(carResponse.getPrice()))
                .brand(carResponse.getBrand())
                .model(carResponse.getModel())
                .bodywork(carResponse.getBodywork())
                .fuelType(carResponse.getFuelType())
                .enginePower(carResponse.getEnginePower())
                .engineCapacity(carResponse.getEngineCapacity())
                .gearShiftBox(carResponse.getGearShiftBox())
                .vehicleDrive(carResponse.getVehicleDrive())
                .color(carResponse.getColor())
                .baseConfigurationDto(configurationInOrderResponseDTO)
                .configurationDto(configurationInOrderResponseDTO)
                .build();

    }


}
