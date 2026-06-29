package ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates;

import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.AssemblyOrderCarInStockCore;

public class CreatedAssemblyOrderInStockState implements AssemblyOrderInStockState {

    @Override
    public boolean tryAssemble(AssemblyOrderCarInStockCore orderInStock) {
        orderInStock.state = new AssembledAssemblyOrderInStockState();
        return true;
    }

    @Override
    public boolean tryFail(AssemblyOrderCarInStockCore orderInStock) {
        orderInStock.state = new FailedAssemblyOrderInStockState();
        return true;
    }
}
