package ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates;

import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.AssemblyOrderCarInStockCore;

public class FailedAssemblyOrderInStockState implements AssemblyOrderInStockState {
    @Override
    public boolean tryAssemble(AssemblyOrderCarInStockCore orderInStock) {
        return false;
    }

    @Override
    public boolean tryFail(AssemblyOrderCarInStockCore orderInStock) {
        return false;
    }
}
