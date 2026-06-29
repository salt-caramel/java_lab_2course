package ru.tkachenko.mapper.car;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInOrderEntity;
import ru.tkachenko.mapper.configuration.ConfigurationInOrderMapper;

@Component
public class ConverterFromConfigurationToConfigurationEntity extends AbstractConverter<ConfigurationInOrder, ConfigurationInOrderEntity> {

    final private ConfigurationInOrderMapper mapper;

    @Autowired
    public ConverterFromConfigurationToConfigurationEntity(ConfigurationInOrderMapper mapper){
        this.mapper = mapper;
    }

    @Override
    protected ConfigurationInOrderEntity convert(ConfigurationInOrder source) {
        return mapper.toEntity(source);
    }
}
