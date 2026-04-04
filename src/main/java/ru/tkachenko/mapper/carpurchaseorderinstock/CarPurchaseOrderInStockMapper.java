package ru.tkachenko.mapper.carpurchaseorderinstock;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreResponseDTO;

@Component
public class CarPurchaseOrderInStockMapper {
    final ModelMapper mapper;

    public CarPurchaseOrderInStockMapper(){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        ConverterFromClassStateToEnumStateOrderInStock converterFromClassToEnum = new ConverterFromClassStateToEnumStateOrderInStock();
        ConverterFromEnumStateToClassStateOrderInStock converterFromEnumToClass = new ConverterFromEnumStateToClassStateOrderInStock();

        TypeMap<CarPurchaseOrderInStockCore, CarPurchaseOrderInStockCoreEntity> propertyMapper1 = mapper.emptyTypeMap(CarPurchaseOrderInStockCore.class, CarPurchaseOrderInStockCoreEntity.class);
        propertyMapper1.addMappings(
                mapper -> {
                    mapper.using(converterFromClassToEnum).map(CarPurchaseOrderInStockCore::getState, CarPurchaseOrderInStockCoreEntity::setStateEnum);
                    mapper.map(src->new PriceEntity(src.getPrice().getValue()), CarPurchaseOrderInStockCoreEntity::setPrice);
                });

        propertyMapper1.implicitMappings();

        TypeMap<CarPurchaseOrderInStockCoreEntity, CarPurchaseOrderInStockCore> propertyMapper2 = mapper.emptyTypeMap(CarPurchaseOrderInStockCoreEntity.class, CarPurchaseOrderInStockCore.class);
        propertyMapper2.addMappings(
                mapper -> {
                    mapper.using(converterFromEnumToClass).map(CarPurchaseOrderInStockCoreEntity::getStateEnum, CarPurchaseOrderInStockCore::setState);
                    mapper.map(src-> new Price(src.getPrice().getValue()), CarPurchaseOrderInStockCore::setPrice);
                });

        propertyMapper2.implicitMappings();

        TypeMap<CarPurchaseOrderInStockCore, CarPurchaseOrderInStockCoreResponseDTO> propertyMapper3 = mapper.emptyTypeMap(CarPurchaseOrderInStockCore.class, CarPurchaseOrderInStockCoreResponseDTO.class);
        propertyMapper3.addMappings(
                mapper -> {
                    mapper.map(src->src.getClient().getId(), CarPurchaseOrderInStockCoreResponseDTO::setClientId);
                    mapper.map(src->src.getManager().getId(), CarPurchaseOrderInStockCoreResponseDTO::setCarDealershipManagerId);
                    mapper.map(src->src.getCarInOrder().getId(), CarPurchaseOrderInStockCoreResponseDTO::setCarId);
                    mapper.map(src->src.getPrice().getValue(), CarPurchaseOrderInStockCoreResponseDTO::setPrice);
                    mapper.using(converterFromClassToEnum).map(CarPurchaseOrderInStockCore::getState, CarPurchaseOrderInStockCoreResponseDTO::setStateEnum);
                });

        propertyMapper3.implicitMappings();
    }

    public CarPurchaseOrderInStockCoreEntity toEntity(CarPurchaseOrderInStockCore orderInStockCore){
        return mapper.map(orderInStockCore, CarPurchaseOrderInStockCoreEntity.class);
    }

    public CarPurchaseOrderInStockCore toDomain(CarPurchaseOrderInStockCoreEntity entity){
        return mapper.map(entity, CarPurchaseOrderInStockCore.class);
    }

    public CarPurchaseOrderInStockCoreResponseDTO toResponse(CarPurchaseOrderInStockCore orderInStockCore){
        return mapper.map(orderInStockCore, CarPurchaseOrderInStockCoreResponseDTO.class);
    }
}
