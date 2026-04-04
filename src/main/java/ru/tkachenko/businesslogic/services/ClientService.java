package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.clients.entities.Client;
import ru.tkachenko.dataaccess.entities.client.ClientEntity;
import ru.tkachenko.dataaccess.repositories.clientrepositories.ClientJpaRepository;
import ru.tkachenko.dto.client.ClientRequestDTO;
import ru.tkachenko.dto.client.ClientResponseDTO;
import ru.tkachenko.mapper.client.ClientMapper;

import java.util.UUID;

@Service
@Transactional
public class ClientService {
    final private ClientJpaRepository repository;
    final private ClientMapper mapper;
    
    @Autowired
    public ClientService(ClientJpaRepository repository, ClientMapper mapper){
        this.repository = repository;
        this.mapper = mapper;
    }

    public ClientResponseDTO save(ClientRequestDTO clientDTO){
        Client client = mapper.toDomain(clientDTO);
        ClientEntity entity = mapper.toEntity(client);
        entity = repository.save(entity);
        client = mapper.toDomain(entity);
        return mapper.toResponse(client);
    }

    public void deleteClient(UUID id){
        repository.deleteById(id);
    }
}
