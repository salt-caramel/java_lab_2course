package ru.tkachenko.dataaccess.repositories.carpurchaseorderwithspecificconfiguraitionrepositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.orderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationCoreEntity;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarPurchaseOrderWithSpecificConfigurationJpaRepository  extends JpaRepository<CarPurchaseOrderWithSpecificConfigurationCoreEntity, UUID> {
    Page<CarPurchaseOrderWithSpecificConfigurationCoreEntity> findAllByClientId(UUID clientId, Pageable pageable);
    long deleteByIdAndClientId(UUID id, UUID clientId);
    Optional<CarPurchaseOrderWithSpecificConfigurationCoreEntity> findByIdAndClientId(UUID id, UUID clientId);
}
