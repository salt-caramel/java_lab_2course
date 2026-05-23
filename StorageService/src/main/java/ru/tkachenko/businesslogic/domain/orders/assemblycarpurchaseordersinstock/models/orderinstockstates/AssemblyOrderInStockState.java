package ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates;

import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.AssemblyOrderCarInStockCore;


public interface AssemblyOrderInStockState {
    boolean tryAssemble(AssemblyOrderCarInStockCore orderInStock);
    boolean tryFail(AssemblyOrderCarInStockCore orderInStock);
}
