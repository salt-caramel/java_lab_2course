package ru.tkachenko.mapper;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.mapper.car.CarMapper;

@Component
public class ConverterFromCarDomainToCarInOrderEntity extends AbstractConverter<Car, CarInOrderEntity> {

    final private CarMapper carMapper;

    @Autowired
    public ConverterFromCarDomainToCarInOrderEntity(CarMapper carMapper){
        this.carMapper = carMapper;
    }

    @Override
    protected CarInOrderEntity convert(Car source) {
        return carMapper.toCarInOrder(source);
    }
}
