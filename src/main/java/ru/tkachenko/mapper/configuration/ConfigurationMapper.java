package ru.tkachenko.mapper.configuration;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.configurations.entities.CarConfiguration;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationEntity;
import ru.tkachenko.dto.configuration.ConfigurationResponseDTO;

@Component
public class ConfigurationMapper {
    final private ModelMapper mapper;

    @Autowired
    public ConfigurationMapper(ConverterFromDetailEntityMapToDetailMap converterFromDetailEntityMapToDetailMap,
                               ConverterFromDetailMapToDetailEntityMap converterFromDetailMapToDetailEntityMap){
        this.mapper = new ModelMapper();
        this.mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        ConverterFomDetailMapToDetailArray converterFomDetailMapToDetailArray = new ConverterFomDetailMapToDetailArray();

        TypeMap<CarConfiguration, ConfigurationEntity> propertyMapper1 =
                mapper.createTypeMap(CarConfiguration.class, ConfigurationEntity.class);

        propertyMapper1.addMappings(mapper -> {
            mapper.using(converterFromDetailMapToDetailEntityMap)
                    .map(CarConfiguration::getDetails, ConfigurationEntity::setDetails);
        });

        TypeMap<ConfigurationEntity, CarConfiguration> propertyMapper2 =
                mapper.createTypeMap(ConfigurationEntity.class, CarConfiguration.class);

        propertyMapper2.addMappings(
                mapper -> {
                    mapper.using(converterFromDetailEntityMapToDetailMap)
                            .map(ConfigurationEntity::getDetails, CarConfiguration::setDetails);
                }
        );

        TypeMap<CarConfiguration, ConfigurationResponseDTO> propertyMapper3 =
                mapper.createTypeMap(CarConfiguration.class, ConfigurationResponseDTO.class);

        propertyMapper3.addMappings(
                mapper->{
                    mapper.using(converterFomDetailMapToDetailArray)
                            .map(CarConfiguration::getDetails, ConfigurationResponseDTO::setDetails);
                }
        );
    }

    public ConfigurationEntity toEntity(CarConfiguration configuration){
        return mapper.map(configuration, ConfigurationEntity.class);
    }

    public CarConfiguration toDomain(ConfigurationEntity entity){
        return mapper.map(entity, CarConfiguration.class);
    }

    public ConfigurationResponseDTO toResponse(CarConfiguration configuration){
        return mapper.map(configuration, ConfigurationResponseDTO.class);
    }

}
