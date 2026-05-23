package ru.tkachenko.mapper.configuration;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.businesslogic.messaging.events.Event;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationAddEvent;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationDeleteEvent;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationEditEvent;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInWarehouseEntity;
import ru.tkachenko.dto.configuration.ConfigurationInWarehouseResponseDTO;

import java.util.UUID;

@Component
public class ConfigurationInWarehouseMapper {
    final private ModelMapper mapper;

    @Autowired
    public ConfigurationInWarehouseMapper(ConverterFromDetailEntityMapToDetailMap converterFromDetailEntityMapToDetailMap,
                                          ConverterFromDetailMapToDetailEntityMap converterFromDetailMapToDetailEntityMap){
        this.mapper = new ModelMapper();
        this.mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        ConverterFomDetailMapToDetailArray converterFomDetailMapToDetailArray = new ConverterFomDetailMapToDetailArray();

        TypeMap<ConfigurationInWarehouse, ConfigurationInWarehouseEntity> propertyMapper1 =
                mapper.createTypeMap(ConfigurationInWarehouse.class, ConfigurationInWarehouseEntity.class);

        propertyMapper1.addMappings(mapper -> {
            mapper.using(converterFromDetailMapToDetailEntityMap)
                    .map(ConfigurationInWarehouse::getDetails, ConfigurationInWarehouseEntity::setDetails);
        });

        TypeMap<ConfigurationInWarehouseEntity, ConfigurationInWarehouse> propertyMapper2 =
                mapper.createTypeMap(ConfigurationInWarehouseEntity.class, ConfigurationInWarehouse.class);

        propertyMapper2.addMappings(
                mapper -> {
                    mapper.using(converterFromDetailEntityMapToDetailMap)
                            .map(ConfigurationInWarehouseEntity::getDetails, ConfigurationInWarehouse::setDetails);
                }
        );

        TypeMap<ConfigurationInWarehouse, ConfigurationInWarehouseResponseDTO> propertyMapper3 =
                mapper.createTypeMap(ConfigurationInWarehouse.class, ConfigurationInWarehouseResponseDTO.class);

        propertyMapper3.addMappings(
                mapper->{
                    mapper.using(converterFomDetailMapToDetailArray)
                            .map(ConfigurationInWarehouse::getDetails, ConfigurationInWarehouseResponseDTO::setDetails);
                }
        );

        TypeMap<ConfigurationInWarehouse, ConfigurationEditEvent> propertyMapper4 =
                mapper.createTypeMap(ConfigurationInWarehouse.class, ConfigurationEditEvent.class);

        propertyMapper4.addMappings(
                mapper->{
                    mapper.using(converterFomDetailMapToDetailArray)
                            .map(ConfigurationInWarehouse::getDetails, ConfigurationEditEvent::setDetails);
                }
        );

        TypeMap<ConfigurationInWarehouse, ConfigurationAddEvent> propertyMapper5 =
                mapper.createTypeMap(ConfigurationInWarehouse.class, ConfigurationAddEvent.class);

        propertyMapper5.addMappings(
                mapper->{
                    mapper.using(converterFomDetailMapToDetailArray)
                            .map(ConfigurationInWarehouse::getDetails, ConfigurationAddEvent::setDetails);
                }
        );

    }

    public ConfigurationInWarehouseEntity toEntity(ConfigurationInWarehouse configuration){
        return mapper.map(configuration, ConfigurationInWarehouseEntity.class);
    }

    public ConfigurationInWarehouse toDomain(ConfigurationInWarehouseEntity entity){
        return mapper.map(entity, ConfigurationInWarehouse.class);
    }

    public ConfigurationInWarehouseResponseDTO toResponse(ConfigurationInWarehouse configuration){
        return mapper.map(configuration, ConfigurationInWarehouseResponseDTO.class);
    }

    public ConfigurationEditEvent toEditEvent(ConfigurationInWarehouse configuration) {
        return mapper.map(configuration, ConfigurationEditEvent.class);
    }

    public ConfigurationAddEvent toAddEvent(ConfigurationInWarehouse configuration) {
        return mapper.map(configuration, ConfigurationAddEvent.class);
    }

    public ConfigurationDeleteEvent toDeleteEvent(UUID id) {
        return new ConfigurationDeleteEvent(id);
    }
}
