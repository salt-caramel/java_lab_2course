package ru.tkachenko.dataaccess.clientrepositories;

import ru.tkachenko.businesslogic.domain.clients.Client;

import java.util.Collection;
import java.util.UUID;

public interface ClientRepository {
    void add(Client client);
    Client getById(UUID clientId);
    void deleteById(UUID clientId);
    void update(Client newClient);
    Collection<Client> getAll();
}
