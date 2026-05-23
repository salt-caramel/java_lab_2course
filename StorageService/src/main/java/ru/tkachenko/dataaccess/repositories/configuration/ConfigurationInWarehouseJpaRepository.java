package ru.tkachenko.dataaccess.repositories.configuration;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInWarehouseEntity;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConfigurationInWarehouseJpaRepository extends JpaRepository<ConfigurationInWarehouseEntity, UUID> {
    @EntityGraph(type = EntityGraph.EntityGraphType.FETCH, value = "configuration-graph")
    Optional<ConfigurationInWarehouseEntity> findById(UUID uuid);
}
