package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.OrderInStockStatesEnum;

public class PlacedOrderInStockState implements OrderInStockState {
    @Override
    public boolean tryApproveByManager(CarPurchaseOrderInStockCore orderInStock) {
        orderInStock.state = new ManageApprovedOrderInStockState();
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
        orderInStock.state = new CanceledOrderInStockState();
        return true;
    }
}
