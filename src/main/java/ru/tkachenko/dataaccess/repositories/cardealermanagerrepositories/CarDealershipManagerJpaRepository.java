package ru.tkachenko.dataaccess.repositories.cardealermanagerrepositories;

import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.cardealershipmanger.CarDealershipManagerEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.UUID;

@Repository
public interface CarDealershipManagerJpaRepository extends BaseJpaEntityRepository<CarDealershipManagerEntity, UUID> {
}
