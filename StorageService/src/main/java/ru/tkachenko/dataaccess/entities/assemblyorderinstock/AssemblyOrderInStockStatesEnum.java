package ru.tkachenko.dataaccess.entities.assemblyorderinstock;

import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates.AssembledAssemblyOrderInStockState;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates.AssemblyOrderInStockState;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates.CreatedAssemblyOrderInStockState;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates.FailedAssemblyOrderInStockState;

public enum AssemblyOrderInStockStatesEnum {
    CREATED{
        public AssemblyOrderInStockState getStateClass(){
            return new CreatedAssemblyOrderInStockState();
        }
    },
    ASSEMBLED{
        public AssemblyOrderInStockState getStateClass(){
            return new AssembledAssemblyOrderInStockState();
        }
    },
    FAIL{
        public AssemblyOrderInStockState getStateClass(){
            return new FailedAssemblyOrderInStockState();
        }
    };

    public abstract AssemblyOrderInStockState getStateClass();
}
