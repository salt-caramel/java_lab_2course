package ru.tkachenko.dataaccess.repositories.clientrepositories;

import org.springframework.stereotype.Repository;
import ru.tkachenko.dataaccess.entities.client.ClientEntity;
import ru.tkachenko.dataaccess.repositories.BaseJpaEntityRepository;

import java.util.UUID;

@Repository
public interface ClientJpaRepository extends BaseJpaEntityRepository<ClientEntity, UUID> {
}
