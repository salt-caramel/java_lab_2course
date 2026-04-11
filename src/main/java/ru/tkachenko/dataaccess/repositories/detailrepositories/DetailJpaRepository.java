package ru.tkachenko.dataaccess.repositories.detailrepositories;

import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.details.DetailEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.UUID;

@Repository
public interface DetailJpaRepository extends BaseJpaEntityRepository<DetailEntity, UUID> {
}
