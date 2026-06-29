package ru.tkachenko.mapper.testdrivecar;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;
import ru.tkachenko.mapper.car.CarInOrderMapper;

@Component
public class ConverterFromCarToCarInStockEntity extends AbstractConverter<CarInOrder, CarInStockInOrderEntity> {

    final public CarInOrderMapper carMapper;

    @Autowired
    public ConverterFromCarToCarInStockEntity(CarInOrderMapper carMapper){
        this.carMapper = carMapper;
    }

    @Override
    protected CarInStockInOrderEntity convert(CarInOrder source) {
        return carMapper.toCarInStock(source);
    }
}
