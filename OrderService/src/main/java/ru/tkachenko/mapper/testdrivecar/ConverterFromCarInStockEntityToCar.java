package ru.tkachenko.mapper.testdrivecar;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;
import ru.tkachenko.mapper.car.CarInOrderMapper;

@Component
public class ConverterFromCarInStockEntityToCar extends AbstractConverter<CarInStockInOrderEntity, CarInOrder> {

    final public CarInOrderMapper carMapper;

    @Autowired
    public ConverterFromCarInStockEntityToCar(CarInOrderMapper carMapper){
        this.carMapper = carMapper;
    }

    @Override
    protected CarInOrder convert(CarInStockInOrderEntity source) {
        return carMapper.toDomain(source);
    }
}
