package ru.tkachenko.mapper.assemblycarpurchaseorderwithspecificconfiguration;

import org.modelmapper.AbstractConverter;
import org.springframework.stereotype.Component;
import ru.tkachenko.mapper.MyMappingException;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.*;
import ru.tkachenko.dataaccess.entities.assemblycarpurchaseorderwithspecificconfiguration.AssemblyOrderWithSpecificConfigurationStateEnum;

@Component
public class ConverterFromClassStateToEnumStateOrderWithSpecificConfiguration extends AbstractConverter<AssemblyOrderWithSpecificConfigurationState, AssemblyOrderWithSpecificConfigurationStateEnum> {
    @Override
    protected AssemblyOrderWithSpecificConfigurationStateEnum convert(AssemblyOrderWithSpecificConfigurationState source) {
        if(source instanceof AssembledAssemblyOrderWithSpecificConfigurationState){
            return AssemblyOrderWithSpecificConfigurationStateEnum.ASSEMBLED;
        }else  if (source instanceof CreatedAssemblyOrderWithSpecificConfigurationState){
            return AssemblyOrderWithSpecificConfigurationStateEnum.CREATED;
        }else  if(source instanceof FailedAssemblyOrderWithSpecificConfigurationState){
            return AssemblyOrderWithSpecificConfigurationStateEnum.FAIL;
        }
        throw new MyMappingException("невозможное состояние заказа на машину со специальной конфигурацией");
    }
}
