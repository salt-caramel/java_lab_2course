package ru.tkachenko.dataaccess.repositories.detail;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.details.DetailInOrderEntity;

import java.util.UUID;

@Repository
public interface DetailOrderJpaRepository  extends JpaRepository<DetailInOrderEntity, UUID> {
}
