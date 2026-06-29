package ru.tkachenko.dataaccess.repositories.carpurchaseorderinstockrepositoties;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.orderinstock.CarPurchaseOrderInStockCoreEntity;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarPurchaseOrderInStockJpaRepository  extends JpaRepository<CarPurchaseOrderInStockCoreEntity, UUID> {
    Page<CarPurchaseOrderInStockCoreEntity> findAllByClientId(UUID clientId, Pageable pageable);
    long deleteByIdAndClientId(UUID id, UUID clientId);
    Optional<CarPurchaseOrderInStockCoreEntity> findByIdAndClientId(UUID id, UUID clientId);
}
