package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;

public class PlacedOrderInStockState implements OrderInStockState {
    @Override
    public boolean tryApproveByManager(CarPurchaseOrderInStockCore orderInStock) {
        orderInStock.setState(new ManageApprovedOrderInStockState());
        return true;
    }

    @Override
    public boolean tryAwaitPayment(CarPurchaseOrderInStockCore orderInStock) {
        return false;
    }

    @Override
    public boolean tryPay(CarPurchaseOrderInStockCore orderInStock) {
        return false;
    }

    @Override
    public boolean tryReadyForIssue(CarPurchaseOrderInStockCore orderInStock) {
        return false;
    }

    @Override
    public boolean tryComplete(CarPurchaseOrderInStockCore orderInStock) {
        return false;
    }

    @Override
    public boolean tryCancel(CarPurchaseOrderInStockCore orderInStock) {
        orderInStock.setState(new CanceledOrderInStockState());
        return true;
    }
}
