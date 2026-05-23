package ru.tkachenko.dataaccess.repositories.cartotestdriverepositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.testdrivecar.TestDriveCarEntity;

import java.util.UUID;

@Repository
public interface TestDriveCarJpaRepository  extends JpaRepository<TestDriveCarEntity, UUID> {
}
