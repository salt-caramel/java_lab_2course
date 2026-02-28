package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;


public interface OrderInStockState {
    boolean tryApproveByManager(CarPurchaseOrderInStockCore orderInStock);
    boolean tryAwaitPayment(CarPurchaseOrderInStockCore orderInStock);
    boolean tryPay(CarPurchaseOrderInStockCore orderInStock);
    boolean tryReadyForIssue(CarPurchaseOrderInStockCore orderInStock);
    boolean tryComplete(CarPurchaseOrderInStockCore orderInStock);
    boolean tryCancel(CarPurchaseOrderInStockCore orderInStock);
}
