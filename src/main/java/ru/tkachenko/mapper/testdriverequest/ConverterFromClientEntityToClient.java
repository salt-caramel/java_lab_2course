package ru.tkachenko.mapper.testdriverequest;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.clients.entities.Client;
import ru.tkachenko.dataaccess.entities.client.ClientEntity;
import ru.tkachenko.mapper.client.ClientMapper;

@Component
public class ConverterFromClientEntityToClient extends AbstractConverter<ClientEntity, Client> {

    final private ClientMapper clientMapper;

    @Autowired
    public ConverterFromClientEntityToClient(ClientMapper clientMapper){
        this.clientMapper = clientMapper;
    }

    @Override
    protected Client convert(ClientEntity source) {
        return clientMapper.toDomain(source);
    }
}
