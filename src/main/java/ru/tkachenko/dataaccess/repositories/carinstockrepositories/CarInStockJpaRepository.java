package ru.tkachenko.dataaccess.repositories.carinstockrepositories;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.UUID;

@Repository
public interface CarInStockJpaRepository extends BaseJpaEntityRepository<CarInStockEntity, UUID>, JpaSpecificationExecutor<CarInStockEntity> {
}
