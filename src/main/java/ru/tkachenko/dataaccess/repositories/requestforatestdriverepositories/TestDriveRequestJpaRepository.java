package ru.tkachenko.dataaccess.repositories.requestforatestdriverepositories;

import ru.tkachenko.businesslogic.domain.requestsforatestdrive.entities.TestDriveRequest;
import ru.tkachenko.dataaccess.entities.testdriverequests.TestDriveRequestEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.UUID;

public interface TestDriveRequestJpaRepository extends BaseJpaEntityRepository<TestDriveRequestEntity, UUID> {
}
