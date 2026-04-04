package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.systemadministrators.entities.SystemAdministrator;
import ru.tkachenko.dataaccess.entities.systemadministrator.SystemAdministratorEntity;
import ru.tkachenko.dataaccess.repositories.systemadministrationrepositories.SystemAdministratorJpaRepository;
import ru.tkachenko.dto.systemadministrator.SystemAdministratorRequestDTO;
import ru.tkachenko.dto.systemadministrator.SystemAdministratorResponseDTO;
import ru.tkachenko.mapper.systemadministrator.SystemAdministratorMapper;

import java.util.UUID;

@Service
@Transactional
public class SystemAdministratorService {
    final private SystemAdministratorJpaRepository repository;
    final private SystemAdministratorMapper mapper;

    @Autowired
    public SystemAdministratorService(SystemAdministratorJpaRepository repository, SystemAdministratorMapper mapper){
        this.repository=repository;
        this.mapper = mapper;
    }

    public SystemAdministratorResponseDTO save(SystemAdministratorRequestDTO administratorDTO){
        SystemAdministrator administrator = mapper.toDomain(administratorDTO);
        SystemAdministratorEntity entity = mapper.toEntity(administrator);
        entity = repository.save(entity);
        administrator = mapper.toDomain(entity);
        return mapper.toResponse(administrator);
    }

    public void deleteSystemAdministrator(UUID id){
        repository.deleteById(id);
    }
}
