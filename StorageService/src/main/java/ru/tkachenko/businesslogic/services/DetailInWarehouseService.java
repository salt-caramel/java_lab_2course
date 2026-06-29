package ru.tkachenko.businesslogic.services;

import org.slf4j.MDC;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.services.OutboxEventService;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.details.DetailInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.repositories.detail.DetailInWarehouseJpaRepository;
import ru.tkachenko.dto.detail.DetailInWarehouseRequestDTO;
import ru.tkachenko.dto.detail.DetailInWarehouseResponseDTO;
import ru.tkachenko.mapper.detail.DetailInWarehouseMapper;

import java.util.*;

@Service
@Slf4j
@Transactional
public class DetailInWarehouseService {
    final private DetailInWarehouseJpaRepository repository;
    final private DetailInWarehouseMapper mapper;
    final private OutboxEventService outboxEventService;

    @Autowired
    public DetailInWarehouseService(DetailInWarehouseJpaRepository repository,
                                    DetailInWarehouseMapper mapper,
                                    OutboxEventService outboxEventService){
        this.repository = repository;
        this.mapper = mapper;
        this.outboxEventService = outboxEventService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public DetailInWarehouseResponseDTO addCompetableModel(UUID detailId, String brand, String model){
        DetailInWarehouseEntity oldEntity = repository.findById(detailId).orElseThrow(() -> new EntityNotFoundException("нет детали с таким айди"));
        DetailInWarehouse detailInWarehouse = mapper.toDomain(oldEntity);
        if (!detailInWarehouse.getSupportedModels().containsKey(brand)){
            detailInWarehouse.getSupportedModels().put(brand, new HashSet<String>());
        }
        detailInWarehouse.getSupportedModels().get(brand).add(model);
        DetailInWarehouseEntity newEntity = mapper.toEntity(detailInWarehouse);
        newEntity.setCreatedAt(oldEntity.getCreatedAt());
        newEntity = repository.save(newEntity);
        detailInWarehouse = mapper.toDomain(newEntity);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.DETAIL, EventSubtype.EDIT, mapper.toEditEvent(detailInWarehouse));

        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие изменения детали на складе сохранено в outbox");
        MDC.clear();

        return mapper.toResponse(detailInWarehouse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public DetailInWarehouseResponseDTO save(DetailInWarehouseRequestDTO detailInWarehouseRequestDTO){
        DetailInWarehouse detailInWarehouse = mapper.toDomain(detailInWarehouseRequestDTO);
        DetailInWarehouseEntity entity = mapper.toEntity(detailInWarehouse);
        entity = repository.save(entity);
        detailInWarehouse = mapper.toDomain(entity);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.DETAIL, EventSubtype.ADD, mapper.toAddEvent(detailInWarehouse));
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие создания детали на складе сохранено в outbox");
        MDC.clear();

        return mapper.toResponse(detailInWarehouse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public Page<DetailInWarehouseResponseDTO> viewDetails(Pageable pageable){
        return repository.findAll(pageable).map(mapper::toDomain).map(mapper::toResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public DetailInWarehouseResponseDTO viewDetail(UUID carId){
        DetailInWarehouseEntity detailEntity = repository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("детали с таким айди не найдено"));
        DetailInWarehouse detailInWarehouse = mapper.toDomain(detailEntity);
        return mapper.toResponse(detailInWarehouse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public void deleteDetail(UUID id){
        repository.deleteById(id);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.DETAIL, EventSubtype.DELETE, mapper.toDeleteEvent(id));
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие удаления детали на складе сохранено в outbox");
        MDC.clear();

    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public DetailInWarehouseResponseDTO addDetailsToWarehouse(UUID id, Integer quantity){
        DetailInWarehouseEntity oldEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("нет детали с таким айди"));

        DetailInWarehouse detailInWarehouse = mapper.toDomain(oldEntity);
        detailInWarehouse.addRemains(quantity);
        DetailInWarehouseEntity newEntity = mapper.toEntity(detailInWarehouse);
        newEntity.setCreatedAt(oldEntity.getCreatedAt());
        newEntity = repository.save(newEntity);
        detailInWarehouse = mapper.toDomain(newEntity);
        return mapper.toResponse(detailInWarehouse);

    }
}
