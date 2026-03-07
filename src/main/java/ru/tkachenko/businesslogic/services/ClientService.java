package ru.tkachenko.businesslogic.services;

import lombok.AllArgsConstructor;
import ru.tkachenko.businesslogic.domain.clients.Client;
import ru.tkachenko.dataaccess.clientrepositories.ClientRepository;

@AllArgsConstructor
public class ClientService {
    ClientRepository clientRepository;

    public Client add(){
        Client client = new Client();
        clientRepository.add(client);
        return client;
    }
}
