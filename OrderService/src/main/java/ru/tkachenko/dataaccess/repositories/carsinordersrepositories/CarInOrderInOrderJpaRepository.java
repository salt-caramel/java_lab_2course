package ru.tkachenko.dataaccess.repositories.carsinordersrepositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderInOrderEntity;

import java.util.UUID;

@Repository
public interface CarInOrderInOrderJpaRepository  extends JpaRepository<CarInOrderInOrderEntity, UUID> {

}
