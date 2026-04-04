package ru.tkachenko.mapper.car;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configurations.entities.CarConfiguration;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationEntity;
import ru.tkachenko.dto.configuration.ConfigurationResponseDTO;
import ru.tkachenko.mapper.configuration.ConfigurationMapper;

@Component
public class ConverterFromConfigurationToResponseConfiguration extends AbstractConverter<CarConfiguration, ConfigurationResponseDTO> {

    final private ConfigurationMapper mapper;

    @Autowired
    public ConverterFromConfigurationToResponseConfiguration(ConfigurationMapper mapper){
        this.mapper = mapper;
    }

    @Override
    protected ConfigurationResponseDTO convert(CarConfiguration source) {
        return mapper.toResponse(source);
    }
}
