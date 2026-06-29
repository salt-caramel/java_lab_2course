package ru.tkachenko.mapper.configuration;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.businesslogic.messaging.events.Event;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationAddEvent;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationEditEvent;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInOrderEntity;
import ru.tkachenko.dto.configuration.ConfigurationInOrderResponseDTO;

@Component
public class ConfigurationInOrderMapper {
    final private ModelMapper mapper;

    @Autowired
    public ConfigurationInOrderMapper(ConverterFromDetailEntityMapToDetailMap converterFromDetailEntityMapToDetailMap,
                                      ConverterFromDetailMapToDetailEntityMap converterFromDetailMapToDetailEntityMap){
        this.mapper = new ModelMapper();
        this.mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        ConverterFomDetailMapToDetailArray converterFomDetailMapToDetailArray = new ConverterFomDetailMapToDetailArray();

        TypeMap<ConfigurationInOrder, ConfigurationInOrderEntity> propertyMapper1 =
                mapper.createTypeMap(ConfigurationInOrder.class, ConfigurationInOrderEntity.class);

        propertyMapper1.addMappings(mapper -> {
            mapper.using(converterFromDetailMapToDetailEntityMap)
                    .map(ConfigurationInOrder::getDetails, ConfigurationInOrderEntity::setDetails);
        });

        TypeMap<ConfigurationInOrderEntity, ConfigurationInOrder> propertyMapper2 =
                mapper.createTypeMap(ConfigurationInOrderEntity.class, ConfigurationInOrder.class);

        propertyMapper2.addMappings(
                mapper -> {
                    mapper.using(converterFromDetailEntityMapToDetailMap)
                            .map(ConfigurationInOrderEntity::getDetails, ConfigurationInOrder::setDetails);
                }
        );

        TypeMap<ConfigurationInOrder, ConfigurationInOrderResponseDTO> propertyMapper3 =
                mapper.createTypeMap(ConfigurationInOrder.class, ConfigurationInOrderResponseDTO.class);

        propertyMapper3.addMappings(
                mapper->{
                    mapper.using(converterFomDetailMapToDetailArray)
                            .map(ConfigurationInOrder::getDetails, ConfigurationInOrderResponseDTO::setDetails);
                }
        );

        TypeMap<ConfigurationInOrder, ConfigurationAddEvent> propertyMapper4 =
                mapper.createTypeMap(ConfigurationInOrder.class, ConfigurationAddEvent.class);

        propertyMapper4.addMappings(
                mapper->{
                    mapper.using(converterFomDetailMapToDetailArray)
                            .map(ConfigurationInOrder::getDetails, ConfigurationAddEvent::setDetails);
                }
        );

        TypeMap<ConfigurationInOrder, ConfigurationEditEvent> propertyMapper5 =
                mapper.createTypeMap(ConfigurationInOrder.class, ConfigurationEditEvent.class);

        propertyMapper5.addMappings(
                mapper->{
                    mapper.using(converterFomDetailMapToDetailArray)
                            .map(ConfigurationInOrder::getDetails, ConfigurationEditEvent::setDetails);
                }
        );

    }

    public ConfigurationInOrderEntity toEntity(ConfigurationInOrder configuration){
        return mapper.map(configuration, ConfigurationInOrderEntity.class);
    }

    public ConfigurationInOrder toDomain(ConfigurationInOrderEntity entity){
        return mapper.map(entity, ConfigurationInOrder.class);
    }

    public ConfigurationInOrderResponseDTO toResponse(ConfigurationInOrder configuration){
        return mapper.map(configuration, ConfigurationInOrderResponseDTO.class);
    }

    public Event toAddEvent(ConfigurationInOrder configuration) {
        return mapper.map(configuration, ConfigurationAddEvent.class);
    }

    public Event toEditEvent(ConfigurationInOrder configuration) {
        return mapper.map(configuration, ConfigurationEditEvent.class);
    }
}
