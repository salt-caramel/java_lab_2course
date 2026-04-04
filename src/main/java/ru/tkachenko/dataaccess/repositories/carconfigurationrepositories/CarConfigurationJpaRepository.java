package ru.tkachenko.dataaccess.repositories.carconfigurationrepositories;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarConfigurationJpaRepository extends BaseJpaEntityRepository<ConfigurationEntity, UUID> {
    @EntityGraph(type = EntityGraph.EntityGraphType.FETCH, value = "configuration-graph")
    Optional<ConfigurationEntity> findById(UUID uuid);
}
