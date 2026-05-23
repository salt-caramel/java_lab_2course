package ru.tkachenko.mapper;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;
import ru.tkachenko.mapper.car.CarInWarehouseMapper;

@Component
public class ConverterFromCarEntityToCarDomain extends AbstractConverter<CarInStockInWarehouseEntity, CarInWarehouse> {

    final private CarInWarehouseMapper carMapper;

    @Autowired
    public ConverterFromCarEntityToCarDomain(CarInWarehouseMapper carMapper){
        this.carMapper = carMapper;
    }

    @Override
    protected CarInWarehouse convert(CarInStockInWarehouseEntity source) {
        return carMapper.toDomain(source);
    }
}
