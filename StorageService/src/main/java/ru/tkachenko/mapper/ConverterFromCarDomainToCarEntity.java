package ru.tkachenko.mapper;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;
import ru.tkachenko.mapper.car.CarInWarehouseMapper;

@Component
public class ConverterFromCarDomainToCarEntity extends AbstractConverter<CarInWarehouse, CarInStockInWarehouseEntity> {

    final private CarInWarehouseMapper carMapper;

    @Autowired
    public ConverterFromCarDomainToCarEntity(CarInWarehouseMapper carMapper){
        this.carMapper = carMapper;
    }

    @Override
    protected CarInStockInWarehouseEntity convert(CarInWarehouse source) {
        return carMapper.toEntity(source);
    }
}
