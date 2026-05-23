package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockInOrderCore;

public class ManageApprovedOrderInStockState implements OrderInStockState {
    @Override
    public boolean tryApproveByManager(CarPurchaseOrderInStockInOrderCore orderInStock) {
        return false;
    }

    @Override
    public boolean tryAwaitPayment(CarPurchaseOrderInStockInOrderCore orderInStock) {
        orderInStock.state = new AwaytingPaymentOrderInStockState();
        return true;
    }

    @Override
    public boolean tryPay(CarPurchaseOrderInStockInOrderCore orderInStock) {
        return false;
    }

    @Override
    public boolean tryReadyForIssue(CarPurchaseOrderInStockInOrderCore orderInStock) {
        return false;
    }

    @Override
    public boolean tryComplete(CarPurchaseOrderInStockInOrderCore orderInStock) {
        return false;
    }

    @Override
    public boolean tryCancel(CarPurchaseOrderInStockInOrderCore orderInStock) {
        orderInStock.state = new CanceledOrderInStockState();
        return true;
    }
}
