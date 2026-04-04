package ru.tkachenko.mapper.car;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configurations.entities.CarConfiguration;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationEntity;
import ru.tkachenko.mapper.configuration.ConfigurationMapper;

@Component
public class ConverterFromConfigurationToConfigurationEntity extends AbstractConverter<CarConfiguration, ConfigurationEntity> {

    final private ConfigurationMapper mapper;

    @Autowired
    public ConverterFromConfigurationToConfigurationEntity(ConfigurationMapper mapper){
        this.mapper = mapper;
    }

    @Override
    protected ConfigurationEntity convert(CarConfiguration source) {
        return mapper.toEntity(source);
    }
}
