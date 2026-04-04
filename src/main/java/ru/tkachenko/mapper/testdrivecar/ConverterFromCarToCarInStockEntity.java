package ru.tkachenko.mapper.testdrivecar;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.mapper.car.CarMapper;

@Component
public class ConverterFromCarToCarInStockEntity extends AbstractConverter<Car, CarInStockEntity> {

    final public CarMapper carMapper;

    @Autowired
    public ConverterFromCarToCarInStockEntity(CarMapper carMapper){
        this.carMapper = carMapper;
    }

    @Override
    protected CarInStockEntity convert(Car source) {
        return carMapper.toCarInStock(source);
    }
}
