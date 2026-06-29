package ru.tkachenko.dataaccess.repositories.carinstockrepositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;

import java.util.UUID;

@Repository
public interface CarInStockInOrderJpaRepository  extends JpaRepository<CarInStockInOrderEntity, UUID> {
}
