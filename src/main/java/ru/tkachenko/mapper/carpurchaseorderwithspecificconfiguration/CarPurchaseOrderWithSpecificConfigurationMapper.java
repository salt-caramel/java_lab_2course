package ru.tkachenko.mapper.carpurchaseorderwithspecificconfiguration;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCore;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationCoreEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationResponseDTO;
import ru.tkachenko.mapper.ConverterFromCarDomainToCarInOrderEntity;
import ru.tkachenko.mapper.ConverterFromCarInOrderEntityToCarDomain;
import ru.tkachenko.mapper.carpurchaseorderinstock.ConverterFromClassStateToEnumStateOrderInStock;
import ru.tkachenko.mapper.carpurchaseorderinstock.ConverterFromEnumStateToClassStateOrderInStock;

@Component
public class CarPurchaseOrderWithSpecificConfigurationMapper {
    final private ModelMapper mapper;
    final private ConverterFromClassStateToEnumStateOrderWithSpecificConfiguration converterFromClassStateToEnumStateOrderWithSpecificConfiguration;
    final private ConverterFromEnumStateToClassStateOrderWithSpecificConfiguration converterFromEnumStateToClassStateOrderWithSpecificConfiguration;
    final private ConverterFromCarInOrderEntityToCarDomain converterFromCarEntityToCarDomain;
    final private ConverterFromCarDomainToCarInOrderEntity converterFromCarDomainToCarInOrderEntity;

    @Autowired
    public CarPurchaseOrderWithSpecificConfigurationMapper(ConverterFromCarInOrderEntityToCarDomain converterFromCarEntityToCarDomain,
                                                           ConverterFromCarDomainToCarInOrderEntity converterFromCarDomainToCarInOrderEntity,
                                                           ConverterFromClassStateToEnumStateOrderWithSpecificConfiguration converterFromClassStateToEnumStateOrderWithSpecificConfiguration,
                                                           ConverterFromEnumStateToClassStateOrderWithSpecificConfiguration converterFromEnumStateToClassStateOrderWithSpecificConfiguration){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        this.converterFromClassStateToEnumStateOrderWithSpecificConfiguration = converterFromClassStateToEnumStateOrderWithSpecificConfiguration;
        this.converterFromEnumStateToClassStateOrderWithSpecificConfiguration = converterFromEnumStateToClassStateOrderWithSpecificConfiguration;
        this.converterFromCarEntityToCarDomain = converterFromCarEntityToCarDomain;
        this.converterFromCarDomainToCarInOrderEntity = converterFromCarDomainToCarInOrderEntity;


        TypeMap<CarPurchaseOrderWithSpecificConfigurationCore, CarPurchaseOrderWithSpecificConfigurationCoreEntity> propertyMapper1 =
                mapper.emptyTypeMap(CarPurchaseOrderWithSpecificConfigurationCore.class, CarPurchaseOrderWithSpecificConfigurationCoreEntity.class);
        propertyMapper1.addMappings(
                mapper -> {
                    mapper.using(converterFromClassStateToEnumStateOrderWithSpecificConfiguration)
                    .map(CarPurchaseOrderWithSpecificConfigurationCore::getState, CarPurchaseOrderWithSpecificConfigurationCoreEntity::setStateEnum);
                    mapper.map(src->new PriceEntity(src.getPrice().getValue()), CarPurchaseOrderWithSpecificConfigurationCoreEntity::setPrice);
                    mapper.using(converterFromCarDomainToCarInOrderEntity).map(CarPurchaseOrderWithSpecificConfigurationCore::getCarInOrder, CarPurchaseOrderWithSpecificConfigurationCoreEntity::setCarInOrder);
                });

        propertyMapper1.implicitMappings();

        TypeMap<CarPurchaseOrderWithSpecificConfigurationCoreEntity, CarPurchaseOrderWithSpecificConfigurationCore> propertyMapper2 =
                mapper.emptyTypeMap(CarPurchaseOrderWithSpecificConfigurationCoreEntity.class, CarPurchaseOrderWithSpecificConfigurationCore.class);
        propertyMapper2.addMappings(
                mapper -> {
                    mapper.using(converterFromEnumStateToClassStateOrderWithSpecificConfiguration)
                    .map(CarPurchaseOrderWithSpecificConfigurationCoreEntity::getStateEnum, CarPurchaseOrderWithSpecificConfigurationCore::setState);
                    mapper.map(src-> new Price(src.getPrice().getValue()), CarPurchaseOrderWithSpecificConfigurationCore::setPrice);
                    mapper.using(converterFromCarEntityToCarDomain).map(CarPurchaseOrderWithSpecificConfigurationCoreEntity::getCarInOrder, CarPurchaseOrderWithSpecificConfigurationCore::setCarInOrder);
                });
        propertyMapper2.implicitMappings();


        TypeMap<CarPurchaseOrderWithSpecificConfigurationCore, CarPurchaseOrderWithSpecificConfigurationResponseDTO> propertyMapper3 =
                mapper.emptyTypeMap(CarPurchaseOrderWithSpecificConfigurationCore.class, CarPurchaseOrderWithSpecificConfigurationResponseDTO.class);
        propertyMapper3.addMappings(
                mapper -> {
                    mapper.map(src->src.getCarInOrder().getId(), CarPurchaseOrderWithSpecificConfigurationResponseDTO::setCarId);
                    mapper.map(src->src.getPrice().getValue(), CarPurchaseOrderWithSpecificConfigurationResponseDTO::setPrice);
                    mapper.using(converterFromClassStateToEnumStateOrderWithSpecificConfiguration)
                    .map(CarPurchaseOrderWithSpecificConfigurationCore::getState, CarPurchaseOrderWithSpecificConfigurationResponseDTO::setStateEnum);
                });
        propertyMapper3.implicitMappings();
    }

    public CarPurchaseOrderWithSpecificConfigurationCoreEntity toEntity(CarPurchaseOrderWithSpecificConfigurationCore orderInStockCore){
        return mapper.map(orderInStockCore, CarPurchaseOrderWithSpecificConfigurationCoreEntity.class);
    }

    public CarPurchaseOrderWithSpecificConfigurationCore toDomain(CarPurchaseOrderWithSpecificConfigurationCoreEntity entity){
        return mapper.map(entity, CarPurchaseOrderWithSpecificConfigurationCore.class);
    }

    public CarPurchaseOrderWithSpecificConfigurationResponseDTO toResponse(CarPurchaseOrderWithSpecificConfigurationCore orderInStockCore){
        return mapper.map(orderInStockCore, CarPurchaseOrderWithSpecificConfigurationResponseDTO.class);
    }
}
