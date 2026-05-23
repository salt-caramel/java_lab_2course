package ru.tkachenko.dataaccess.repositories.events;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.entities.event.EventStatus;

import java.util.List;
import java.util.UUID;

@Repository
public interface EventInWarehouseJpaRepository extends JpaRepository<EventEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e from events e where e.status = :status " +
            "AND e.removed = false " +
            "order by e.createdAt ASC")
    List<EventEntity> findEventsForPublish(EventStatus status, Pageable pageable);
}
