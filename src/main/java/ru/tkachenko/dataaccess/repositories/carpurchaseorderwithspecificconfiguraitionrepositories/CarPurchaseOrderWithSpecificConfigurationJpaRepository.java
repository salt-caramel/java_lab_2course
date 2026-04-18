package ru.tkachenko.dataaccess.repositories.carpurchaseorderwithspecificconfiguraitionrepositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCore;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationCoreEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarPurchaseOrderWithSpecificConfigurationJpaRepository extends BaseJpaEntityRepository<CarPurchaseOrderWithSpecificConfigurationCoreEntity, UUID> {
    Page<CarPurchaseOrderWithSpecificConfigurationCoreEntity> findAllByClientId(UUID clientId, Pageable pageable);
    long deleteByIdAndClientId(UUID id, UUID clientId);
    Optional<CarPurchaseOrderWithSpecificConfigurationCoreEntity> findByIdAndClientId(UUID id, UUID clientId);
}
