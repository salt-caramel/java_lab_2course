package ru.tkachenko.mapper.testdrivecar;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.dto.car.CarResponseDTO;
import ru.tkachenko.mapper.car.CarMapper;

@Component
public class ConverterFromCarToCarResponseDTO extends AbstractConverter<Car, CarResponseDTO> {

    final public CarMapper carMapper;

    @Autowired
    public ConverterFromCarToCarResponseDTO(CarMapper carMapper){
        this.carMapper = carMapper;
    }

    @Override
    protected CarResponseDTO convert(Car source) {
        return carMapper.toResponse(source);
    }
}
