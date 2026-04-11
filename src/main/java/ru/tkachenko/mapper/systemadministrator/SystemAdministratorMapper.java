package ru.tkachenko.mapper.systemadministrator;

import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.systemadministrators.entities.SystemAdministrator;
import ru.tkachenko.dataaccess.entities.systemadministrator.SystemAdministratorEntity;
import ru.tkachenko.dto.systemadministrator.SystemAdministratorRequestDTO;
import ru.tkachenko.dto.systemadministrator.SystemAdministratorResponseDTO;

@Component
public class SystemAdministratorMapper {
    final ModelMapper mapper;

    public SystemAdministratorMapper(){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);
    }

    public SystemAdministrator toDomain(SystemAdministratorRequestDTO requestDTO){
        return mapper.map(requestDTO, SystemAdministrator.class);
    }

    public SystemAdministratorEntity toEntity(SystemAdministrator administrator){
        return mapper.map(administrator, SystemAdministratorEntity.class);
    }

    public SystemAdministrator toDomain(SystemAdministratorEntity entity){
        return mapper.map(entity, SystemAdministrator.class);
    }

    public SystemAdministratorResponseDTO toResponse(SystemAdministrator administrator){
        return mapper.map(administrator, SystemAdministratorResponseDTO.class);
    }
}
