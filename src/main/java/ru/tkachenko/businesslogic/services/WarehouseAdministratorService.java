package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.warehouseadministrators.entities.WarehouseAdministrator;
import ru.tkachenko.dataaccess.entities.warehouseadministrator.WarehouseAdministratorEntity;
import ru.tkachenko.dataaccess.repositories.warehouseadministratrorepositories.WarehouseAdministratorJpaRepository;
import ru.tkachenko.dto.warehouseadministrator.WarehouseAdministratorRequestDTO;
import ru.tkachenko.dto.warehouseadministrator.WarehouseAdministratorResponseDTO;
import ru.tkachenko.mapper.warehouseadministrator.WarehouseAdministratorMapper;

import java.util.UUID;

@Service
@Transactional
public class WarehouseAdministratorService {
    final private WarehouseAdministratorJpaRepository repository;
    final private WarehouseAdministratorMapper mapper;

    @Autowired
    public WarehouseAdministratorService(WarehouseAdministratorJpaRepository repository, WarehouseAdministratorMapper mapper){
        this.repository = repository;
        this.mapper = mapper;
    }

    public WarehouseAdministratorResponseDTO save(WarehouseAdministratorRequestDTO administratorDTO){
        WarehouseAdministrator administrator = mapper.toDomain(administratorDTO);
        WarehouseAdministratorEntity entity = mapper.toEntity(administrator);
        entity = repository.save(entity);
        administrator = mapper.toDomain(entity);
        return mapper.toResponse(administrator);
    }

    public void deleteWarehouseAdministrator(UUID id){
        repository.deleteById(id);
    }

}
