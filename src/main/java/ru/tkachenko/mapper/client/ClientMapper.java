package ru.tkachenko.mapper.client;

import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.clients.entities.Client;
import ru.tkachenko.dataaccess.entities.client.ClientEntity;
import ru.tkachenko.dto.client.ClientRequestDTO;
import ru.tkachenko.dto.client.ClientResponseDTO;

@Component
public class ClientMapper {
    final ModelMapper mapper;

    public ClientMapper(){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);
    }

    public Client toDomain(ClientRequestDTO requestDTO){
        return mapper.map(requestDTO, Client.class);
    }

    public ClientEntity toEntity(Client client){
        return mapper.map(client, ClientEntity.class);
    }

    public Client toDomain(ClientEntity entity){
        return mapper.map(entity, Client.class);
    }

    public ClientResponseDTO toResponse(Client client){
        return mapper.map(client, ClientResponseDTO.class);
    }
}
