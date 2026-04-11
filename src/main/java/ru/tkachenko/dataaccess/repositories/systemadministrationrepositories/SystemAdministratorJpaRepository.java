package ru.tkachenko.dataaccess.repositories.systemadministrationrepositories;

import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.systemadministrator.SystemAdministratorEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.UUID;

@Repository
public interface SystemAdministratorJpaRepository extends BaseJpaEntityRepository<SystemAdministratorEntity, UUID> {
}
