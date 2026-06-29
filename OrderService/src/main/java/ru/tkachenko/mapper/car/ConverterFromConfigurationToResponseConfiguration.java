package ru.tkachenko.mapper.car;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.dto.configuration.ConfigurationInOrderResponseDTO;
import ru.tkachenko.mapper.configuration.ConfigurationInOrderMapper;

@Component
public class ConverterFromConfigurationToResponseConfiguration extends AbstractConverter<ConfigurationInOrder, ConfigurationInOrderResponseDTO> {

    final private ConfigurationInOrderMapper mapper;

    @Autowired
    public ConverterFromConfigurationToResponseConfiguration(ConfigurationInOrderMapper mapper){
        this.mapper = mapper;
    }

    @Override
    protected ConfigurationInOrderResponseDTO convert(ConfigurationInOrder source) {
        return mapper.toResponse(source);
    }
}
