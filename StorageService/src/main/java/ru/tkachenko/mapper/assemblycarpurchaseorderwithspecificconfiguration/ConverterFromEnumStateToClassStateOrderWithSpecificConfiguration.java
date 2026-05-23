package ru.tkachenko.mapper.assemblycarpurchaseorderwithspecificconfiguration;

import org.modelmapper.AbstractConverter;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.*;
import ru.tkachenko.dataaccess.entities.assemblycarpurchaseorderwithspecificconfiguration.AssemblyOrderWithSpecificConfigurationStateEnum;

@Component
public class ConverterFromEnumStateToClassStateOrderWithSpecificConfiguration extends AbstractConverter<AssemblyOrderWithSpecificConfigurationStateEnum, AssemblyOrderWithSpecificConfigurationState> {
    @Override
    protected AssemblyOrderWithSpecificConfigurationState convert(AssemblyOrderWithSpecificConfigurationStateEnum source) {
        return source.getStateClass();
    }
}
