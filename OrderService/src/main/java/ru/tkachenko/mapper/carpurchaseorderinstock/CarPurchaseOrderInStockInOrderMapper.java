package ru.tkachenko.mapper.carpurchaseorderinstock;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockInOrderCore;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderInStockEventType;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderSentForApprovalInStorageOrderInStockEvent;
import ru.tkachenko.dataaccess.entities.orderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO;
import ru.tkachenko.mapper.ConverterFromCarDomainToCarInOrderEntity;
import ru.tkachenko.mapper.ConverterFromCarInOrderEntityToCarDomain;

@Component
public class CarPurchaseOrderInStockInOrderMapper {
    final private ModelMapper mapper;
    final private ConverterFromCarInOrderEntityToCarDomain converterFromCarEntityToCarDomain;
    final private ConverterFromCarDomainToCarInOrderEntity converterFromCarDomainToCarInOrderEntity;
    final private ConverterFromClassStateToEnumStateOrderInStock converterFromClassToEnum;
    final private ConverterFromEnumStateToClassStateOrderInStock converterFromEnumToClass;


    @Autowired
    public CarPurchaseOrderInStockInOrderMapper(ConverterFromCarInOrderEntityToCarDomain converterFromCarEntityToCarDomain,
                                                ConverterFromCarDomainToCarInOrderEntity converterFromCarDomainToCarInOrderEntity,
                                                ConverterFromClassStateToEnumStateOrderInStock converterFromClassToEnum,
                                                ConverterFromEnumStateToClassStateOrderInStock converterFromEnumToClass){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        this.converterFromClassToEnum = converterFromClassToEnum;
        this.converterFromEnumToClass = converterFromEnumToClass;
        this.converterFromCarEntityToCarDomain = converterFromCarEntityToCarDomain;
        this.converterFromCarDomainToCarInOrderEntity = converterFromCarDomainToCarInOrderEntity;

        TypeMap<CarPurchaseOrderInStockInOrderCore, CarPurchaseOrderInStockCoreEntity> propertyMapper1 = mapper.emptyTypeMap(CarPurchaseOrderInStockInOrderCore.class, CarPurchaseOrderInStockCoreEntity.class);
        propertyMapper1.addMappings(
                mapper -> {
                    mapper.using(converterFromClassToEnum).map(CarPurchaseOrderInStockInOrderCore::getState, CarPurchaseOrderInStockCoreEntity::setState);
                    mapper.map(src->new PriceEntity(src.getPrice().getValue()), CarPurchaseOrderInStockCoreEntity::setPrice);
                    mapper.using(converterFromCarDomainToCarInOrderEntity).map(CarPurchaseOrderInStockInOrderCore::getCarInOrder, CarPurchaseOrderInStockCoreEntity::setCarInOrder);
                });

        propertyMapper1.implicitMappings();

        TypeMap<CarPurchaseOrderInStockCoreEntity, CarPurchaseOrderInStockInOrderCore> propertyMapper2 = mapper.emptyTypeMap(CarPurchaseOrderInStockCoreEntity.class, CarPurchaseOrderInStockInOrderCore.class);
        propertyMapper2.addMappings(
                mapper -> {
                    mapper.using(converterFromEnumToClass).map(CarPurchaseOrderInStockCoreEntity::getState, CarPurchaseOrderInStockInOrderCore::setState);
                    mapper.map(src-> new Price(src.getPrice().getValue()), CarPurchaseOrderInStockInOrderCore::setPrice);
                    mapper.using(converterFromCarEntityToCarDomain).map(CarPurchaseOrderInStockCoreEntity::getCarInOrder, CarPurchaseOrderInStockInOrderCore::setCarInOrder);
                });

        propertyMapper2.implicitMappings();

        TypeMap<CarPurchaseOrderInStockInOrderCore, CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO> propertyMapper3 = mapper.emptyTypeMap(CarPurchaseOrderInStockInOrderCore.class, CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO.class);
        propertyMapper3.addMappings(
                mapper -> {
                    mapper.map(src->src.getCarInOrder().getId(), CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO::setCarId);
                    mapper.map(src->src.getPrice().getValue(), CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO::setPrice);
                    mapper.using(converterFromClassToEnum).map(CarPurchaseOrderInStockInOrderCore::getState, CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO::setStateEnum);
                });

        propertyMapper3.implicitMappings();
    }

    public CarPurchaseOrderInStockCoreEntity toEntity(CarPurchaseOrderInStockInOrderCore orderInStockCore){
        return mapper.map(orderInStockCore, CarPurchaseOrderInStockCoreEntity.class);
    }

    public CarPurchaseOrderInStockInOrderCore toDomain(CarPurchaseOrderInStockCoreEntity entity){
        return mapper.map(entity, CarPurchaseOrderInStockInOrderCore.class);
    }

    public CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO toResponse(CarPurchaseOrderInStockInOrderCore orderInStockCore){
        return mapper.map(orderInStockCore, CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO.class);
    }

    public OrderSentForApprovalInStorageOrderInStockEvent toOrderSentForApprovalOrderInStock(CarPurchaseOrderInStockInOrderCore core, OrderInStockEventType orderInStockEventType) {
        OrderSentForApprovalInStorageOrderInStockEvent orderInStockEvent = OrderSentForApprovalInStorageOrderInStockEvent.builder()
                .sourceOrderId(core.getId())
                .carInStockId(core.getCarInStockId())
                .type(orderInStockEventType)
                .build();
        return orderInStockEvent;
    }
}
