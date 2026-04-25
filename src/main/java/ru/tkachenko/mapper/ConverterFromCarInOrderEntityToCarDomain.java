package ru.tkachenko.mapper;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.mapper.car.CarMapper;

@Component
public class ConverterFromCarInOrderEntityToCarDomain extends AbstractConverter<CarInOrderEntity, Car> {

    final private CarMapper carMapper;

    @Autowired
    public ConverterFromCarInOrderEntityToCarDomain(CarMapper carMapper){
        this.carMapper = carMapper;
    }

    @Override
    protected Car convert(CarInOrderEntity source) {
        return carMapper.toDomain(source);
    }
}
