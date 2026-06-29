package ru.tkachenko.mapper;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderInOrderEntity;
import ru.tkachenko.mapper.car.CarInOrderMapper;

@Component
public class ConverterFromCarDomainToCarInOrderEntity extends AbstractConverter<CarInOrder, CarInOrderInOrderEntity> {

    final private CarInOrderMapper carMapper;

    @Autowired
    public ConverterFromCarDomainToCarInOrderEntity(CarInOrderMapper carMapper){
        this.carMapper = carMapper;
    }

    @Override
    protected CarInOrderInOrderEntity convert(CarInOrder source) {
        return carMapper.toCarInOrder(source);
    }
}
