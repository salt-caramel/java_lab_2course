package ru.tkachenko.dataaccess.clientrepositories;

import ru.tkachenko.businesslogic.domain.clients.Client;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;

import java.util.UUID;

public interface ClienRepository {
    void add(Client client);
    Client getById(UUID clientId);
    void deleteById(UUID clientId);
}
