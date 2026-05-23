package ru.tkachenko.mapper.assemblycarpurchaseorderinstock;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.AssemblyOrderCarInStockCore;
import ru.tkachenko.dataaccess.entities.assemblyorderinstock.AssemblyOrderCarInStockCoreEntity;
import ru.tkachenko.dto.assemblycarpurchaseorderinstock.AssemblyCarPurchaseOrderInStockCoreResponseDTO;
import ru.tkachenko.mapper.ConverterFromCarDomainToCarEntity;
import ru.tkachenko.mapper.ConverterFromCarDomainToCarResponse;
import ru.tkachenko.mapper.ConverterFromCarEntityToCarDomain;

@Component
public class AssemblyCarPurchaseOrderInStockMapper {
    final private ModelMapper mapper;
    final private ConverterFromCarEntityToCarDomain converterFromCarEntityToCarDomain;
    final private ConverterFromCarDomainToCarEntity converterFromCarDomainToCarEntity;
    final private ConverterFromClassStateToEnumStateOrderInStock converterFromClassToEnum;
    final private ConverterFromEnumStateToClassStateOrderInStock converterFromEnumToClass;
    final private ConverterFromCarDomainToCarResponse converterFromCarDomainToCarResponse;


    @Autowired
    public AssemblyCarPurchaseOrderInStockMapper(ConverterFromCarEntityToCarDomain converterFromCarEntityToCarDomain,
                                                 ConverterFromCarDomainToCarEntity converterFromCarDomainToCarEntity,
                                                 ConverterFromClassStateToEnumStateOrderInStock converterFromClassToEnum,
                                                 ConverterFromEnumStateToClassStateOrderInStock converterFromEnumToClass,
                                                 ConverterFromCarDomainToCarResponse converterFromCarDomainToCarResponse){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        this.converterFromClassToEnum = converterFromClassToEnum;
        this.converterFromEnumToClass = converterFromEnumToClass;
        this.converterFromCarEntityToCarDomain = converterFromCarEntityToCarDomain;
        this.converterFromCarDomainToCarEntity = converterFromCarDomainToCarEntity;
        this.converterFromCarDomainToCarResponse = converterFromCarDomainToCarResponse;

        TypeMap<AssemblyOrderCarInStockCore, AssemblyOrderCarInStockCoreEntity> propertyMapper1 = mapper.emptyTypeMap(AssemblyOrderCarInStockCore.class, AssemblyOrderCarInStockCoreEntity.class);
        propertyMapper1.addMappings(
                mapper -> {
                    mapper.using(converterFromClassToEnum).map(AssemblyOrderCarInStockCore::getState, AssemblyOrderCarInStockCoreEntity::setState);
                    mapper.using(converterFromCarDomainToCarEntity).map(AssemblyOrderCarInStockCore::getCarInStock, AssemblyOrderCarInStockCoreEntity::setCarInStock);
                });

        propertyMapper1.implicitMappings();

        TypeMap<AssemblyOrderCarInStockCoreEntity, AssemblyOrderCarInStockCore> propertyMapper2 = mapper.emptyTypeMap(AssemblyOrderCarInStockCoreEntity.class, AssemblyOrderCarInStockCore.class);
        propertyMapper2.addMappings(
                mapper -> {
                    mapper.using(converterFromEnumToClass).map(AssemblyOrderCarInStockCoreEntity::getState, AssemblyOrderCarInStockCore::setState);
                    mapper.using(converterFromCarEntityToCarDomain).map(AssemblyOrderCarInStockCoreEntity::getCarInStock, AssemblyOrderCarInStockCore::setCarInStock);
                });

        propertyMapper2.implicitMappings();

        TypeMap<AssemblyOrderCarInStockCore, AssemblyCarPurchaseOrderInStockCoreResponseDTO> propertyMapper3 = mapper.emptyTypeMap(AssemblyOrderCarInStockCore.class, AssemblyCarPurchaseOrderInStockCoreResponseDTO.class);
        propertyMapper3.addMappings(
                mapper -> {
                    mapper.using(converterFromCarDomainToCarResponse).map(src->src.getCarInStock(), AssemblyCarPurchaseOrderInStockCoreResponseDTO::setCarInStock);
                    mapper.using(converterFromClassToEnum).map(AssemblyOrderCarInStockCore::getState, AssemblyCarPurchaseOrderInStockCoreResponseDTO::setState);
                });

        propertyMapper3.implicitMappings();
    }

    public AssemblyOrderCarInStockCoreEntity toEntity(AssemblyOrderCarInStockCore orderInStockCore){
        return mapper.map(orderInStockCore, AssemblyOrderCarInStockCoreEntity.class);
    }

    public AssemblyOrderCarInStockCore toDomain(AssemblyOrderCarInStockCoreEntity entity){
        return mapper.map(entity, AssemblyOrderCarInStockCore.class);
    }

    public AssemblyCarPurchaseOrderInStockCoreResponseDTO toResponse(AssemblyOrderCarInStockCore orderInStockCore){
        return mapper.map(orderInStockCore, AssemblyCarPurchaseOrderInStockCoreResponseDTO.class);
    }
}
