package ru.tkachenko.mapper.carpurchaseorderwithspecificconfiguration;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCoreInOrder;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderWithSpecificConfigurationEventType;
import ru.tkachenko.dataaccess.entities.orderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationCoreEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO;
import ru.tkachenko.mapper.ConverterFromCarDomainToCarInOrderEntity;
import ru.tkachenko.mapper.ConverterFromCarInOrderEntityToCarDomain;

@Component
public class CarPurchaseOrderWithSpecificConfigurationInOrderMapper {
    final private ModelMapper mapper;
    final private ConverterFromClassStateToEnumStateOrderWithSpecificConfiguration converterFromClassStateToEnumStateOrderWithSpecificConfiguration;
    final private ConverterFromEnumStateToClassStateOrderWithSpecificConfiguration converterFromEnumStateToClassStateOrderWithSpecificConfiguration;
    final private ConverterFromCarInOrderEntityToCarDomain converterFromCarEntityToCarDomain;
    final private ConverterFromCarDomainToCarInOrderEntity converterFromCarDomainToCarInOrderEntity;

    @Autowired
    public CarPurchaseOrderWithSpecificConfigurationInOrderMapper(ConverterFromCarInOrderEntityToCarDomain converterFromCarEntityToCarDomain,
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


        TypeMap<CarPurchaseOrderWithSpecificConfigurationCoreInOrder, CarPurchaseOrderWithSpecificConfigurationCoreEntity> propertyMapper1 =
                mapper.emptyTypeMap(CarPurchaseOrderWithSpecificConfigurationCoreInOrder.class, CarPurchaseOrderWithSpecificConfigurationCoreEntity.class);
        propertyMapper1.addMappings(
                mapper -> {
                    mapper.using(converterFromClassStateToEnumStateOrderWithSpecificConfiguration)
                    .map(CarPurchaseOrderWithSpecificConfigurationCoreInOrder::getState, CarPurchaseOrderWithSpecificConfigurationCoreEntity::setState);
                    mapper.map(src->new PriceEntity(src.getPrice().getValue()), CarPurchaseOrderWithSpecificConfigurationCoreEntity::setPrice);
                    mapper.using(converterFromCarDomainToCarInOrderEntity).map(CarPurchaseOrderWithSpecificConfigurationCoreInOrder::getCarInOrder, CarPurchaseOrderWithSpecificConfigurationCoreEntity::setCarInOrder);
                });

        propertyMapper1.implicitMappings();

        TypeMap<CarPurchaseOrderWithSpecificConfigurationCoreEntity, CarPurchaseOrderWithSpecificConfigurationCoreInOrder> propertyMapper2 =
                mapper.emptyTypeMap(CarPurchaseOrderWithSpecificConfigurationCoreEntity.class, CarPurchaseOrderWithSpecificConfigurationCoreInOrder.class);
        propertyMapper2.addMappings(
                mapper -> {
                    mapper.using(converterFromEnumStateToClassStateOrderWithSpecificConfiguration)
                    .map(CarPurchaseOrderWithSpecificConfigurationCoreEntity::getState, CarPurchaseOrderWithSpecificConfigurationCoreInOrder::setState);
                    mapper.map(src-> new Price(src.getPrice().getValue()), CarPurchaseOrderWithSpecificConfigurationCoreInOrder::setPrice);
                    mapper.using(converterFromCarEntityToCarDomain).map(CarPurchaseOrderWithSpecificConfigurationCoreEntity::getCarInOrder, CarPurchaseOrderWithSpecificConfigurationCoreInOrder::setCarInOrder);
                });
        propertyMapper2.implicitMappings();


        TypeMap<CarPurchaseOrderWithSpecificConfigurationCoreInOrder, CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO> propertyMapper3 =
                mapper.emptyTypeMap(CarPurchaseOrderWithSpecificConfigurationCoreInOrder.class, CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO.class);
        propertyMapper3.addMappings(
                mapper -> {
                    mapper.map(src->src.getCarInOrder().getId(), CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO::setCarId);
                    mapper.map(src->src.getPrice().getValue(), CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO::setPrice);
                    mapper.using(converterFromClassStateToEnumStateOrderWithSpecificConfiguration)
                    .map(CarPurchaseOrderWithSpecificConfigurationCoreInOrder::getState, CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO::setStateEnum);
                });
        propertyMapper3.implicitMappings();
    }

    public CarPurchaseOrderWithSpecificConfigurationCoreEntity toEntity(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfigurationCore){
        return mapper.map(orderWithSpecificConfigurationCore, CarPurchaseOrderWithSpecificConfigurationCoreEntity.class);
    }

    public CarPurchaseOrderWithSpecificConfigurationCoreInOrder toDomain(CarPurchaseOrderWithSpecificConfigurationCoreEntity entity){
        return mapper.map(entity, CarPurchaseOrderWithSpecificConfigurationCoreInOrder.class);
    }

    public CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO toResponse(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfigurationCore) {
        return mapper.map(orderWithSpecificConfigurationCore, CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO.class);
    }

    public OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent toOrderSentForApprovalOrderWithSpecificConfiguration(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration, OrderWithSpecificConfigurationEventType orderWithSpecificConfigurationEventType) {
        OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent orderWithSpecificConfigurationEvent = OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent
                .builder()
                .sourceOrderId(orderWithSpecificConfiguration.getId())
                .carInStockId(orderWithSpecificConfiguration.getCarInStockId())
                .configurationId(orderWithSpecificConfiguration.getCarInOrder().getConfiguration().getId())
                .type(orderWithSpecificConfigurationEventType)
                .build();

        return orderWithSpecificConfigurationEvent;

    }
}
