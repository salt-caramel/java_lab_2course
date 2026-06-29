package ru.tkachenko.dataaccess.repositories.consumeevents;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventEntity;

import java.util.UUID;

@Repository
public interface ConsumeEventsInOrderJpaRepository extends JpaRepository<ConsumeEventEntity, UUID> {
}
