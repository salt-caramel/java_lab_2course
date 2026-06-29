package ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.entities;

import lombok.Getter;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.AssemblyOrderCarInStockCore;


public class AssemblyOrderInStock {
    @Getter
    private AssemblyOrderCarInStockCore orderInStock;

    public AssemblyOrderInStock(AssemblyOrderCarInStockCore orderInStockCore){
        orderInStock = orderInStockCore;
    }

    public boolean tryAssemble() {
        return orderInStock.state.tryAssemble(orderInStock);
    }
    public boolean tryFail(){
        return orderInStock.state.tryFail(orderInStock);
    }
}
