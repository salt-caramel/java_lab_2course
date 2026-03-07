package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;

import java.util.UUID;

public class CarPurchaseOrderInStock {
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

    public UUID getOrderInStockId(){
        return orderInStock.getOrderInStockId();
    }

    public UUID getClientId(){
        return orderInStock.getClientId();
    }

    public UUID getManagerId(){
        return orderInStock.getManagerId();
    }
    public UUID getCarId(){
        return orderInStock.getCarId();
    }

    public void setClientId(UUID id){
        orderInStock.setClientId(id);
    }

    public void setManagerId(UUID id){
        orderInStock.setManagerId(id);
    }
    public void setCarId(UUID id){
        orderInStock.setCarId(id);
    }

}
