package ru.tkachenko.mapper.assemblycarpurchaseorderwithspecificconfiguration;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInWarehouseEntity;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;

@Component
public class ConverterFromConfigurationDomainToConfigurationEntity extends AbstractConverter<ConfigurationInWarehouse, ConfigurationInWarehouseEntity> {

    final private ConfigurationInWarehouseMapper configurationMapper;

    @Autowired
    public ConverterFromConfigurationDomainToConfigurationEntity(ConfigurationInWarehouseMapper configurationMapper){
        this.configurationMapper = configurationMapper;
    }

    @Override
    protected ConfigurationInWarehouseEntity convert(ConfigurationInWarehouse source) {
        return configurationMapper.toEntity(source);
    }
}
