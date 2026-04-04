package ru.tkachenko.mapper.testdriverequest;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.clients.entities.Client;
import ru.tkachenko.dto.client.ClientResponseDTO;
import ru.tkachenko.mapper.client.ClientMapper;

@Component
public class ConverterFromClientToClientResponseDTO extends AbstractConverter<Client, ClientResponseDTO> {

    final private ClientMapper clientMapper;

    @Autowired
    public ConverterFromClientToClientResponseDTO(ClientMapper clientMapper){
        this.clientMapper = clientMapper;
    }

    @Override
    protected ClientResponseDTO convert(Client source) {
        return clientMapper.toResponse(source);
    }
}
