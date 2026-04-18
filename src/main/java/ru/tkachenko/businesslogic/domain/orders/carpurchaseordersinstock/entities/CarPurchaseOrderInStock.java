package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities;

import lombok.Getter;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;


public class CarPurchaseOrderInStock {
    @Getter
    private CarPurchaseOrderInStockCore orderInStock;

    public CarPurchaseOrderInStock(CarPurchaseOrderInStockCore orderInStockCore){
        orderInStock = orderInStockCore;
    }

    public boolean tryApproveByManager() {
        return orderInStock.state.tryApproveByManager(orderInStock);
    }
    public boolean tryAwaitPayment(){
        return orderInStock.state.tryAwaitPayment(orderInStock);
    }
    public boolean tryPay(){
        return orderInStock.state.tryPay(orderInStock);
    }
    public boolean tryReadyForIssue(){
        return orderInStock.state.tryReadyForIssue(orderInStock);
    }
    public boolean tryComplete(){
        return orderInStock.state.tryComplete(orderInStock);
    }
    public boolean tryCancel(){
        return orderInStock.state.tryCancel(orderInStock);
    }

}
