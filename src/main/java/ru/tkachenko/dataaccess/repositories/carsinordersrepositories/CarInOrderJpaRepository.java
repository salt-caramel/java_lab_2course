package ru.tkachenko.dataaccess.repositories.carsinordersrepositories;

import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.UUID;

@Repository
public interface CarInOrderJpaRepository extends BaseJpaEntityRepository<CarInOrderEntity, UUID> {

}
