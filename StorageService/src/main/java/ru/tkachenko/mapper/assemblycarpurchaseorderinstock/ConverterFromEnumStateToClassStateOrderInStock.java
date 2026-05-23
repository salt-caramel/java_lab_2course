package ru.tkachenko.mapper.assemblycarpurchaseorderinstock;

import org.modelmapper.AbstractConverter;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates.*;
import ru.tkachenko.dataaccess.entities.assemblyorderinstock.AssemblyOrderInStockStatesEnum;

@Component
public class ConverterFromEnumStateToClassStateOrderInStock extends AbstractConverter<AssemblyOrderInStockStatesEnum, AssemblyOrderInStockState> {
    @Override
    protected AssemblyOrderInStockState convert(AssemblyOrderInStockStatesEnum source) {
       return source.getStateClass();
    }
}
