package ru.tkachenko.dataaccess.repositories.consumeevents;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.event.ConsumerEventEntity;

import java.util.UUID;

@Repository
public interface ConsumerEventInWarehouseJpaRepository extends JpaRepository<ConsumerEventEntity, UUID> {
}
