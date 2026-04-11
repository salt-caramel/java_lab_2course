package ru.tkachenko.dataaccess.repositories.warehouseadministratrorepositories;

import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.warehouseadministrator.WarehouseAdministratorEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.UUID;

@Repository
public interface WarehouseAdministratorJpaRepository extends BaseJpaEntityRepository<WarehouseAdministratorEntity, UUID> {
}
