package ru.tkachenko.dataaccess.repositories.carinstockrepositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;

import java.util.UUID;

@Repository
public interface CarInStockInWarehouseJpaRepository extends JpaSpecificationExecutor<CarInStockInWarehouseEntity>, JpaRepository<CarInStockInWarehouseEntity, UUID> {
    Page<CarInStockInWarehouseEntity> findByRemainsGreaterThan(int remains, Pageable pageable);
}
