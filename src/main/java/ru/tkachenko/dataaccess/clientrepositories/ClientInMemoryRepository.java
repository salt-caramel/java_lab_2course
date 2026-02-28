package ru.tkachenko.dataaccess.clientrepositories;

import ru.tkachenko.businesslogic.domain.clients.Client;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class ClientInMemoryRepository implements ClientRepository {

    private HashMap<UUID, Client> repository = new HashMap<>();

    @Override
    public void add(Client client) {
        if (client == null) throw new IllegalArgumentException("клиент не может быть полем null");
        repository.put(client.getClientId(), client);
    }

    @Override
    public Client getById(UUID clientId) {
        if (!repository.containsKey(clientId)) throw new EntiyNotFoundException("данных по данному клиенту не найдено");
        return repository.get(clientId);
    }

    @Override
    public void deleteById(UUID clientId) {
        repository.remove(clientId);
    }

    @Override
    public void update(Client newClient) {
        if (newClient == null) throw new IllegalArgumentException("клиент не может быть полем null");
        if (!repository.containsKey(newClient.getClientId())) throw new EntiyNotFoundException("данных по данному клиенту не найдено");
        repository.put(newClient.getClientId(), newClient);
    }

    @Override
    public Collection<Client> getAll() {
        return repository.values();
    }
}
