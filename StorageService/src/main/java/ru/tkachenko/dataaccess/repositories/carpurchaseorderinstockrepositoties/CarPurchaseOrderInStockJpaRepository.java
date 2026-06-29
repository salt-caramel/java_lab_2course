package ru.tkachenko.dataaccess.repositories.carpurchaseorderinstockrepositoties;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.assemblyorderinstock.AssemblyOrderCarInStockCoreEntity;

import java.util.UUID;

@Repository
public interface CarPurchaseOrderInStockJpaRepository extends JpaRepository<AssemblyOrderCarInStockCoreEntity, UUID> {
    boolean existsBySourceOrderId(UUID id);
    AssemblyOrderCarInStockCoreEntity findBySourceOrderId(UUID sourceOrderId);
}
