package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.dataaccess.entities.details.DetailEntity;
import ru.tkachenko.dataaccess.repositories.EntityNotFoundException;
import ru.tkachenko.dataaccess.repositories.detailrepositories.DetailJpaRepository;
import ru.tkachenko.dto.details.DetailRequestDTO;
import ru.tkachenko.dto.details.DetailResponseDTO;
import ru.tkachenko.mapper.detail.DetailMapper;

import java.util.*;

@Service
@Transactional
public class DetailService {
    final private DetailJpaRepository repository;
    final private DetailMapper mapper;

    @Autowired
    public DetailService(DetailJpaRepository repository, DetailMapper mapper){
        this.repository = repository;
        this.mapper = mapper;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public DetailResponseDTO addCompetableModel(UUID detailId, String brand, String model){
        DetailEntity entity = repository.findById(detailId).orElseThrow(() -> new EntityNotFoundException("нет детали с таким айди"));
        Detail detail = mapper.toDomain(entity);
        if (!detail.getSupportedModels().containsKey(brand)){
            detail.getSupportedModels().put(brand, new HashSet<String>());
        }
        detail.getSupportedModels().get(brand).add(model);
        entity = mapper.toEntity(detail);
        entity = repository.save(entity);
        detail = mapper.toDomain(entity);
        return mapper.toResponse(detail);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public DetailResponseDTO add(DetailRequestDTO detailRequestDTO){
        Detail detail = mapper.toDomain(detailRequestDTO);
        DetailEntity entity = mapper.toEntity(detail);
        entity = repository.save(entity);
        detail = mapper.toDomain(entity);
        return mapper.toResponse(detail);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public Page<DetailResponseDTO> viewDetails(Pageable pageable){
        return repository.findAll(pageable).map(mapper::toDomain).map(mapper::toResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public DetailResponseDTO viewDetail(UUID carId){
        DetailEntity detailEntity = repository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("детали с таким айди не найдено"));
        Detail detail = mapper.toDomain(detailEntity);
        return mapper.toResponse(detail);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public void deleteDetail(UUID id){
        repository.deleteById(id);
    }
}
