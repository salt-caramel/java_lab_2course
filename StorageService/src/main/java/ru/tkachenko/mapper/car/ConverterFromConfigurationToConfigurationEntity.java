package ru.tkachenko.mapper.car;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInWarehouseEntity;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;

@Component
public class ConverterFromConfigurationToConfigurationEntity extends AbstractConverter<ConfigurationInWarehouse, ConfigurationInWarehouseEntity> {

    final private ConfigurationInWarehouseMapper mapper;

    @Autowired
    public ConverterFromConfigurationToConfigurationEntity(ConfigurationInWarehouseMapper mapper){
        this.mapper = mapper;
    }

    @Override
    protected ConfigurationInWarehouseEntity convert(ConfigurationInWarehouse source) {
        return mapper.toEntity(source);
    }
}
