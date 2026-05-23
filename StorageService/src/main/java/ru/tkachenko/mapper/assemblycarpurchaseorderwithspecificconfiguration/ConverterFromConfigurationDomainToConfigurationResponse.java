package ru.tkachenko.mapper.assemblycarpurchaseorderwithspecificconfiguration;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.dto.car.CarInWarehouseResponseDTO;
import ru.tkachenko.dto.configuration.ConfigurationInWarehouseResponseDTO;
import ru.tkachenko.mapper.car.CarInWarehouseMapper;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;

@Component
public class ConverterFromConfigurationDomainToConfigurationResponse extends AbstractConverter<ConfigurationInWarehouse, ConfigurationInWarehouseResponseDTO> {

    final private ConfigurationInWarehouseMapper configurationMapper;

    @Autowired
    public ConverterFromConfigurationDomainToConfigurationResponse(ConfigurationInWarehouseMapper configurationMapper){
        this.configurationMapper = configurationMapper;
    }


    @Override
    protected ConfigurationInWarehouseResponseDTO convert(ConfigurationInWarehouse source) {
        return configurationMapper.toResponse(source);
    }
}
