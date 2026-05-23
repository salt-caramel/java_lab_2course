package ru.tkachenko.mapper.assemblycarpurchaseorderinstock;

import org.modelmapper.AbstractConverter;
import org.springframework.stereotype.Component;
import ru.tkachenko.mapper.MyMappingException;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates.*;
import ru.tkachenko.dataaccess.entities.assemblyorderinstock.AssemblyOrderInStockStatesEnum;

@Component
public class ConverterFromClassStateToEnumStateOrderInStock extends AbstractConverter<AssemblyOrderInStockState, AssemblyOrderInStockStatesEnum> {
    @Override
    protected AssemblyOrderInStockStatesEnum convert(AssemblyOrderInStockState source) {
        if (source instanceof CreatedAssemblyOrderInStockState){
            return AssemblyOrderInStockStatesEnum.CREATED;
        } else if (source instanceof AssembledAssemblyOrderInStockState) {
            return AssemblyOrderInStockStatesEnum.ASSEMBLED;
        } else if (source instanceof FailedAssemblyOrderInStockState) {
            return AssemblyOrderInStockStatesEnum.FAIL;
        }
        throw new MyMappingException("невозможное состояние заказа на машину в наличии");
    }
}
