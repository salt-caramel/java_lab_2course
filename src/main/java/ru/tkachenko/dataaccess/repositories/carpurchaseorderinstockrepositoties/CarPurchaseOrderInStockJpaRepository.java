package ru.tkachenko.dataaccess.repositories.carpurchaseorderinstockrepositoties;

import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.UUID;

@Repository
public interface CarPurchaseOrderInStockJpaRepository extends BaseJpaEntityRepository<CarPurchaseOrderInStockCoreEntity, UUID> {
}
