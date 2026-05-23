package ru.tkachenko.mapper.car;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.dto.configuration.ConfigurationInWarehouseResponseDTO;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;

@Component
public class ConverterFromConfigurationToResponseConfiguration extends AbstractConverter<ConfigurationInWarehouse, ConfigurationInWarehouseResponseDTO> {

    final private ConfigurationInWarehouseMapper mapper;

    @Autowired
    public ConverterFromConfigurationToResponseConfiguration(ConfigurationInWarehouseMapper mapper){
        this.mapper = mapper;
    }

    @Override
    protected ConfigurationInWarehouseResponseDTO convert(ConfigurationInWarehouse source) {
        return mapper.toResponse(source);
    }
}
