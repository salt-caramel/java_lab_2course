package ru.tkachenko.dataaccess.clientrepositories;

import ru.tkachenko.businesslogic.domain.clients.Client;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;

import java.util.HashMap;
import java.util.UUID;

public class ClientInMemoryRepository implements ClienRepository{

    private HashMap<UUID, Client> repository = new HashMap<>();

    @Override
    public void add(Client client) {
        repository.put(client.getClientId(), client);
    }

    @Override
    public Client getById(UUID clientId) {
        return repository.get(clientId);
    }

    @Override
    public void deleteById(UUID clientId) {
        repository.remove(clientId);
    }
}
