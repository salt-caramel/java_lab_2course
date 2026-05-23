package ru.tkachenko.mapper;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.dto.car.CarInWarehouseResponseDTO;
import ru.tkachenko.mapper.car.CarInWarehouseMapper;

@Component
public class ConverterFromCarDomainToCarResponse extends AbstractConverter<CarInWarehouse, CarInWarehouseResponseDTO> {

    final private CarInWarehouseMapper carMapper;

    @Autowired
    public ConverterFromCarDomainToCarResponse(CarInWarehouseMapper carMapper){
        this.carMapper = carMapper;
    }


    @Override
    protected CarInWarehouseResponseDTO convert(CarInWarehouse source) {
        return carMapper.toResponse(source);
    }
}
