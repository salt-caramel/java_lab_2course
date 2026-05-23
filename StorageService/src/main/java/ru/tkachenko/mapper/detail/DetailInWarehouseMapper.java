package ru.tkachenko.mapper.detail;

import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.*;
import ru.tkachenko.businesslogic.domain.detail.services.*;
import ru.tkachenko.businesslogic.messaging.events.details.DetailAddEvent;
import ru.tkachenko.businesslogic.messaging.events.details.DetailDeleteEvent;
import ru.tkachenko.businesslogic.messaging.events.details.DetailEditEvent;
import ru.tkachenko.dataaccess.entities.details.*;
import ru.tkachenko.dto.detail.DetailInWarehouseRequestDTO;
import ru.tkachenko.dto.detail.DetailInWarehouseResponseDTO;
import ru.tkachenko.mapper.MyMappingException;

import java.util.UUID;

@Component
public class DetailInWarehouseMapper {
    final private ModelMapper mapper;

    private DetailInWarehouseBuilder detailInWarehouseBuilder;

    public DetailInWarehouseMapper(){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);
    }

    public DetailInWarehouse toDomain(DetailInWarehouseRequestDTO requestDTO){
        String detailType = requestDTO.getDiscriminatorValue();
        switch (detailType) {
            case "Interior" -> detailInWarehouseBuilder = new DetailInWarehouseBuilder(new InteriorInWarehouseFactory());
            case "Rudder" -> detailInWarehouseBuilder = new DetailInWarehouseBuilder(new RudderInWarehouseFactory());
            case "Transmission" -> detailInWarehouseBuilder = new DetailInWarehouseBuilder(new TransmissionInWarehouseFactory());
            case "Wheels" -> detailInWarehouseBuilder = new DetailInWarehouseBuilder(new WheelsInWarehouseFactory());
            case null, default -> throw new IllegalArgumentException("такого типа узла нет");
        }
        return detailInWarehouseBuilder
                .withId(requestDTO.getId())
                .withVariant(requestDTO.getVariant())
                .withPrice(new Price(requestDTO.getPrice()))
                .withModels(requestDTO.getSupportedModels())
                .withRemains(requestDTO.getRemains())
                .build();
    }

    public DetailInWarehouseEntity toEntity(DetailInWarehouse detailInWarehouse){
        if (detailInWarehouse instanceof InteriorInWarehouse){
            return mapper.map(detailInWarehouse, InteriorInWarehouseEntity.class);
        }else if(detailInWarehouse instanceof RudderInWarehouse){
            return mapper.map(detailInWarehouse, RudderInWarehouseEntity.class);
        }else if(detailInWarehouse instanceof WheelsInWarehouse){
            return mapper.map(detailInWarehouse, WheelsInWarehouseEntity.class);
        }else if(detailInWarehouse instanceof TransmissionInWarehouse){
            return mapper.map(detailInWarehouse, TransmissionInWarehouseEntity.class);
        }
        throw new MyMappingException("невозможный вид детали");
    }

    public DetailInWarehouse toDomain(DetailInWarehouseEntity entity){
        if (entity instanceof InteriorInWarehouseEntity){
            return mapper.map(entity, InteriorInWarehouse.class);
        }else if(entity instanceof RudderInWarehouseEntity){
            return mapper.map(entity, RudderInWarehouse.class);
        }else if(entity instanceof WheelsInWarehouseEntity){
            return mapper.map(entity, WheelsInWarehouse.class);
        }else if(entity instanceof TransmissionInWarehouseEntity){
            return mapper.map(entity, TransmissionInWarehouse.class);
        }
        throw new MyMappingException("невозможный вид детали");
    }

    public DetailInWarehouseResponseDTO toResponse(DetailInWarehouse detailInWarehouse){
        DetailInWarehouseResponseDTO dto = DetailInWarehouseResponseDTO
                .builder()
                .id(detailInWarehouse.getId())
                .variant(detailInWarehouse.getVariant())
                .price(detailInWarehouse.getPrice().getValue())
                .discriminatorValue(detailInWarehouse.getClass().getSimpleName())
                .supportedModels(detailInWarehouse.getSupportedModels())
                .remains(detailInWarehouse.getRemains())
                .reserve(detailInWarehouse.getReserve())
                .build();
        return dto;
    }

    public DetailAddEvent toAddEvent(DetailInWarehouse detailInWarehouse){
        DetailAddEvent detailAddEvent = DetailAddEvent
                .builder()
                .id(detailInWarehouse.getId())
                .variant(detailInWarehouse.getVariant())
                .price(detailInWarehouse.getPrice().getValue())
                .discriminatorValue(detailInWarehouse.getClass().getSimpleName())
                .supportedModels(detailInWarehouse.getSupportedModels())
                .build();
        return detailAddEvent;
    }

    public DetailDeleteEvent toDeleteEvent(UUID id){
        return new DetailDeleteEvent(id);
    }

    public DetailEditEvent toEditEvent(DetailInWarehouse detailInWarehouse){
        DetailEditEvent detailEditEvent = DetailEditEvent
                .builder()
                .id(detailInWarehouse.getId())
                .variant(detailInWarehouse.getVariant())
                .price(detailInWarehouse.getPrice().getValue())
                .discriminatorValue(detailInWarehouse.getClass().getSimpleName())
                .supportedModels(detailInWarehouse.getSupportedModels())
                .build();
        return detailEditEvent;
    }
}
