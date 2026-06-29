package ru.tkachenko.mapper.assemblycarpurchaseorderwithspecificconfiguration;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.AssemblyOrderWithSpecificConfigurationCore;
import ru.tkachenko.dataaccess.entities.assemblycarpurchaseorderwithspecificconfiguration.AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity;
import ru.tkachenko.dto.assemblycarpurchaseorderwithspecificconfiguration.AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO;
import ru.tkachenko.mapper.ConverterFromCarDomainToCarEntity;
import ru.tkachenko.mapper.ConverterFromCarDomainToCarResponse;
import ru.tkachenko.mapper.ConverterFromCarEntityToCarDomain;

@Component
public class AssemblyCarPurchaseOrderWithSpecificConfigurationMapper {
    final private ModelMapper mapper;
    final private ConverterFromClassStateToEnumStateOrderWithSpecificConfiguration converterFromClassStateToEnumStateOrderWithSpecificConfiguration;
    final private ConverterFromEnumStateToClassStateOrderWithSpecificConfiguration converterFromEnumStateToClassStateOrderWithSpecificConfiguration;
    final private ConverterFromCarEntityToCarDomain converterFromCarEntityToCarDomain;
    final private ConverterFromCarDomainToCarEntity converterFromCarDomainToCarEntity;
    final private ConverterFromCarDomainToCarResponse converterFromCarDomainToCarResponse;
    final private ConverterFromConfigurationDomainToConfigurationResponse converterFromConfigurationDomainToConfigurationResponse;
    final private ConverterFromConfigurationEntityToConfigurationDomain converterFromConfigurationEntityToConfigurationDomain;
    final private ConverterFromConfigurationDomainToConfigurationEntity converterFromConfigurationDomainToConfigurationEntity;



    @Autowired
    public AssemblyCarPurchaseOrderWithSpecificConfigurationMapper(ConverterFromCarEntityToCarDomain converterFromCarEntityToCarDomain,
                                                                   ConverterFromCarDomainToCarEntity converterFromCarDomainToCarEntity,
                                                                   ConverterFromClassStateToEnumStateOrderWithSpecificConfiguration converterFromClassStateToEnumStateOrderWithSpecificConfiguration,
                                                                   ConverterFromEnumStateToClassStateOrderWithSpecificConfiguration converterFromEnumStateToClassStateOrderWithSpecificConfiguration,
                                                                   ConverterFromCarDomainToCarResponse converterFromCarDomainToCarResponse,
                                                                   ConverterFromConfigurationDomainToConfigurationResponse converterFromConfigurationDomainToConfigurationResponse,
                                                                   ConverterFromConfigurationEntityToConfigurationDomain converterFromConfigurationEntityToConfigurationDomain,
                                                                   ConverterFromConfigurationDomainToConfigurationEntity converterFromConfigurationDomainToConfigurationEntity){

            mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        this.converterFromClassStateToEnumStateOrderWithSpecificConfiguration = converterFromClassStateToEnumStateOrderWithSpecificConfiguration;
        this.converterFromEnumStateToClassStateOrderWithSpecificConfiguration = converterFromEnumStateToClassStateOrderWithSpecificConfiguration;
        this.converterFromCarEntityToCarDomain = converterFromCarEntityToCarDomain;
        this.converterFromCarDomainToCarEntity = converterFromCarDomainToCarEntity;
        this.converterFromCarDomainToCarResponse = converterFromCarDomainToCarResponse;
        this.converterFromConfigurationEntityToConfigurationDomain = converterFromConfigurationEntityToConfigurationDomain;
        this.converterFromConfigurationDomainToConfigurationEntity = converterFromConfigurationDomainToConfigurationEntity;
        this.converterFromConfigurationDomainToConfigurationResponse = converterFromConfigurationDomainToConfigurationResponse;

        TypeMap<AssemblyOrderWithSpecificConfigurationCore, AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity> propertyMapper1 =
                mapper.emptyTypeMap(AssemblyOrderWithSpecificConfigurationCore.class, AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity.class);
        propertyMapper1.addMappings(
                mapper -> {
                    mapper.using(converterFromClassStateToEnumStateOrderWithSpecificConfiguration)
                    .map(AssemblyOrderWithSpecificConfigurationCore::getState, AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity::setState);
                    mapper.using(converterFromCarDomainToCarEntity).map(AssemblyOrderWithSpecificConfigurationCore::getCarInStock, AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity::setCarInStock);
                    mapper.using(converterFromConfigurationDomainToConfigurationEntity).map(AssemblyOrderWithSpecificConfigurationCore::getConfiguration, AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity::setConfiguration);
                });


        propertyMapper1.implicitMappings();

        TypeMap<AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity, AssemblyOrderWithSpecificConfigurationCore> propertyMapper2 =
                mapper.emptyTypeMap(AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity.class, AssemblyOrderWithSpecificConfigurationCore.class);
        propertyMapper2.addMappings(
                mapper -> {
                    mapper.using(converterFromEnumStateToClassStateOrderWithSpecificConfiguration)
                    .map(AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity::getState, AssemblyOrderWithSpecificConfigurationCore::setState);
                    mapper.using(converterFromCarEntityToCarDomain).map(AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity::getCarInStock, AssemblyOrderWithSpecificConfigurationCore::setCarInStock);
                    mapper.using(converterFromConfigurationEntityToConfigurationDomain).map(AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity::getConfiguration, AssemblyOrderWithSpecificConfigurationCore::setConfiguration);
                });
        propertyMapper2.implicitMappings();


        TypeMap<AssemblyOrderWithSpecificConfigurationCore, AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO> propertyMapper3 =
                mapper.emptyTypeMap(AssemblyOrderWithSpecificConfigurationCore.class, AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO.class);
        propertyMapper3.addMappings(
                mapper -> {
                    mapper.using(converterFromCarDomainToCarResponse).map(AssemblyOrderWithSpecificConfigurationCore::getCarInStock, AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO::setCarInStock);
                    mapper.using(converterFromClassStateToEnumStateOrderWithSpecificConfiguration)
                    .map(AssemblyOrderWithSpecificConfigurationCore::getState, AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO::setState);
                    mapper.using(converterFromConfigurationDomainToConfigurationResponse).map(AssemblyOrderWithSpecificConfigurationCore::getConfiguration, AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO::setConfiguration);
                });
        propertyMapper3.implicitMappings();
    }

    public AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity toEntity(AssemblyOrderWithSpecificConfigurationCore orderInStockCore){
        return mapper.map(orderInStockCore, AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity.class);
    }

    public AssemblyOrderWithSpecificConfigurationCore toDomain(AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity entity){
        return mapper.map(entity, AssemblyOrderWithSpecificConfigurationCore.class);
    }

    public AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO toResponse(AssemblyOrderWithSpecificConfigurationCore orderInStockCore){
        return mapper.map(orderInStockCore, AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO.class);
    }
}
