package ru.tkachenko.mapper.assemblycarpurchaseorderwithspecificconfiguration;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInWarehouseEntity;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;

@Component
public class ConverterFromConfigurationEntityToConfigurationDomain extends AbstractConverter<ConfigurationInWarehouseEntity, ConfigurationInWarehouse> {

    final private ConfigurationInWarehouseMapper configurationMapper;

    @Autowired
    public ConverterFromConfigurationEntityToConfigurationDomain(ConfigurationInWarehouseMapper configurationMapper){
        this.configurationMapper = configurationMapper;
    }

    @Override
    protected ConfigurationInWarehouse convert(ConfigurationInWarehouseEntity source) {
        return configurationMapper.toDomain(source);
    }
}
