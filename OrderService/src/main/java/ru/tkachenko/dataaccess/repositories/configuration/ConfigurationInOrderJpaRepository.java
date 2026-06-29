package ru.tkachenko.dataaccess.repositories.configuration;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInOrderEntity;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConfigurationInOrderJpaRepository  extends JpaRepository<ConfigurationInOrderEntity, UUID> {
    @EntityGraph(type = EntityGraph.EntityGraphType.FETCH, value = "configuration-graph")
    Optional<ConfigurationInOrderEntity> findById(UUID uuid);
}
