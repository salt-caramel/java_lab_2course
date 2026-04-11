package ru.tkachenko.dataaccess.repositories.cartottestdriverepositories;

import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.testdrivecar.TestDriveCarEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.UUID;

@Repository
public interface TestDriveCarJpaRepository extends BaseJpaEntityRepository<TestDriveCarEntity, UUID> {
}
