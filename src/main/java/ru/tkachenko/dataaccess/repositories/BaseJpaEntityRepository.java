package ru.tkachenko.dataaccess.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tkachenko.dataaccess.entities.BaseEntity;

import java.io.Serializable;

public interface BaseJpaEntityRepository<T extends BaseEntity, ID extends Serializable> extends JpaRepository<T, ID> {
}
