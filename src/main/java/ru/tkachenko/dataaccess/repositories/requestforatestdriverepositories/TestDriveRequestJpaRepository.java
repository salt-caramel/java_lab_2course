package ru.tkachenko.dataaccess.repositories.requestforatestdriverepositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.tkachenko.businesslogic.domain.requestsforatestdrive.entities.TestDriveRequest;
import ru.tkachenko.dataaccess.entities.testdriverequests.TestDriveRequestEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.Optional;
import java.util.UUID;

public interface TestDriveRequestJpaRepository extends BaseJpaEntityRepository<TestDriveRequestEntity, UUID> {
    Page<TestDriveRequestEntity> findAllByClientId(UUID clientId, Pageable pageable);
    long deleteByIdAndClientId(UUID id, UUID clientId);
    Optional<TestDriveRequestEntity> findByIdAndClientId(UUID id, UUID clientId);
}
