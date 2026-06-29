package ru.tkachenko.dataaccess.repositories.requestforatestdriverepositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.tkachenko.dataaccess.entities.testdriverequests.TestDriveRequestEntity;

import java.util.Optional;
import java.util.UUID;

public interface TestDriveRequestJpaRepository extends JpaRepository<TestDriveRequestEntity, UUID> {
    Page<TestDriveRequestEntity> findAllByClientId(UUID clientId, Pageable pageable);
    long deleteByIdAndClientId(UUID id, UUID clientId);
    Optional<TestDriveRequestEntity> findByIdAndClientId(UUID id, UUID clientId);
}
