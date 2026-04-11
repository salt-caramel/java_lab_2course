package ru.tkachenko.mapper.cardealershipmanager;

import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.entities.CarDealershipManager;
import ru.tkachenko.dataaccess.entities.cardealershipmanger.CarDealershipManagerEntity;
import ru.tkachenko.dto.cardealershipmanager.CarDealershipManagerRequestDTO;
import ru.tkachenko.dto.cardealershipmanager.CarDealershipManagerResponseDTO;

@Component
public class CarDealershipManagerMapper {

    final ModelMapper mapper;

    public CarDealershipManagerMapper(){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);
    }

    public CarDealershipManager toDomain(CarDealershipManagerRequestDTO requestDTO){
        return mapper.map(requestDTO, CarDealershipManager.class);
    }

    public CarDealershipManagerEntity toEntity(CarDealershipManager manager){
        return mapper.map(manager, CarDealershipManagerEntity.class);
    }

    public CarDealershipManager toDomain(CarDealershipManagerEntity entity){
        return mapper.map(entity, CarDealershipManager.class);
    }

    public CarDealershipManagerResponseDTO toResponse(CarDealershipManager manager){
        return mapper.map(manager, CarDealershipManagerResponseDTO.class);
    }
}
