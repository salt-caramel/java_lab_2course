package ru.tkachenko.mapper.testdrivecar;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.dto.car.CarResponseInOrderDTO;
import ru.tkachenko.mapper.car.CarInOrderMapper;

@Component
public class ConverterFromCarToCarResponseDTO extends AbstractConverter<CarInOrder, CarResponseInOrderDTO> {

    final public CarInOrderMapper carMapper;

    @Autowired
    public ConverterFromCarToCarResponseDTO(CarInOrderMapper carMapper){
        this.carMapper = carMapper;
    }

    @Override
    protected CarResponseInOrderDTO convert(CarInOrder source) {
        return carMapper.toResponse(source);
    }
}
