package ru.tkachenko.mapper.detail;

import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.*;
import ru.tkachenko.businesslogic.domain.detail.services.*;
import ru.tkachenko.businesslogic.messaging.events.details.DetailAddEvent;
import ru.tkachenko.businesslogic.messaging.events.details.DetailEditEvent;
import ru.tkachenko.dataaccess.entities.details.*;
import ru.tkachenko.mapper.MyMappingException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

@Component
public class DetailInOrderMapper {
    final private ModelMapper mapper;

    private DetailInOrderBuilder detailInOrderBuilder;

    public DetailInOrderMapper(){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);
    }

    public DetailInOrderEntity toEntity(DetailInOrder detailInOrder){
        if (detailInOrder instanceof InteriorInOrder){
            return mapper.map(detailInOrder, InteriorInOrderEntity.class);
        }else if(detailInOrder instanceof RudderInOrder){
            return mapper.map(detailInOrder, RudderInOrderEntity.class);
        }else if(detailInOrder instanceof WheelsInOrder){
            return mapper.map(detailInOrder, WheelsInOrderEntity.class);
        }else if(detailInOrder instanceof TransmissionInOrder){
            return mapper.map(detailInOrder, TransmissionInOrderEntity.class);
        }
        throw new MyMappingException("невозможный вид детали");
    }

    public DetailInOrder toDomain(DetailInOrderEntity entity){
        if (entity instanceof InteriorInOrderEntity){
            return mapper.map(entity, InteriorInOrder.class);
        }else if(entity instanceof RudderInOrderEntity){
            return mapper.map(entity, RudderInOrder.class);
        }else if(entity instanceof WheelsInOrderEntity){
            return mapper.map(entity, WheelsInOrder.class);
        }else if(entity instanceof TransmissionInOrderEntity){
            return mapper.map(entity, TransmissionInOrder.class);
        }
        throw new MyMappingException("невозможный вид детали");
    }

    public DetailInOrder toDomain(DetailAddEvent detailAddEvent){
        String detailType = detailAddEvent.getDiscriminatorValue();
        switch (detailType) {
            case "InteriorInWarehouse" -> detailInOrderBuilder = new DetailInOrderBuilder(new InteriorInOrderFactory());
            case "RudderInWarehous" -> detailInOrderBuilder = new DetailInOrderBuilder(new RudderInOrderFactory());
            case "TransmissionInWarehouse" -> detailInOrderBuilder = new DetailInOrderBuilder(new TransmissionInOrderFactory());
            case "WheelsInWarehouse" -> detailInOrderBuilder = new DetailInOrderBuilder(new WheelsInOrderFactory());
            case null, default -> throw new IllegalArgumentException("такого типа узла нет");
        }

        return detailInOrderBuilder
                .withId(detailAddEvent.getId())
                .withVariant(detailAddEvent.getVariant())
                .withPrice(new Price(detailAddEvent.getPrice()))
                .withModels(detailAddEvent.getSupportedModels())
                .build();
    }

    public DetailInOrder toDomain(DetailEditEvent detailEditEvent){
        String detailType = detailEditEvent.getDiscriminatorValue();
        switch (detailType) {
            case "InteriorInWarehouse" -> detailInOrderBuilder = new DetailInOrderBuilder(new InteriorInOrderFactory());
            case "RudderInWarehous" -> detailInOrderBuilder = new DetailInOrderBuilder(new RudderInOrderFactory());
            case "TransmissionInWarehouse" -> detailInOrderBuilder = new DetailInOrderBuilder(new TransmissionInOrderFactory());
            case "WheelsInWarehouse" -> detailInOrderBuilder = new DetailInOrderBuilder(new WheelsInOrderFactory());
            case null, default -> throw new IllegalArgumentException("такого типа узла нет");
        }

        return detailInOrderBuilder
                .withId(detailEditEvent.getId())
                .withVariant(detailEditEvent.getVariant())
                .withPrice(new Price(detailEditEvent.getPrice()))
                .withModels(detailEditEvent.getSupportedModels())
                .build();
    }


}
