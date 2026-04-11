package ru.tkachenko.mapper.warehouseadministrator;

import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.warehouseadministrators.entities.WarehouseAdministrator;
import ru.tkachenko.dataaccess.entities.warehouseadministrator.WarehouseAdministratorEntity;
import ru.tkachenko.dto.warehouseadministrator.WarehouseAdministratorRequestDTO;
import ru.tkachenko.dto.warehouseadministrator.WarehouseAdministratorResponseDTO;

@Component
public class WarehouseAdministratorMapper {

    final ModelMapper mapper;

    public WarehouseAdministratorMapper(){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);
    }

    public WarehouseAdministrator toDomain(WarehouseAdministratorRequestDTO requestDTO){
        return mapper.map(requestDTO, WarehouseAdministrator.class);
    }

    public WarehouseAdministratorEntity toEntity(WarehouseAdministrator administrator){
        return mapper.map(administrator, WarehouseAdministratorEntity.class);
    }

    public WarehouseAdministrator toDomain(WarehouseAdministratorEntity entity){
        return mapper.map(entity, WarehouseAdministrator.class);
    }

    public WarehouseAdministratorResponseDTO toResponse(WarehouseAdministrator administrator){
        return mapper.map(administrator, WarehouseAdministratorResponseDTO.class);
    }
}
