package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockInOrderCore;


public interface OrderInStockState {
    boolean tryApproveByManager(CarPurchaseOrderInStockInOrderCore orderInStock);
    boolean tryAwaitPayment(CarPurchaseOrderInStockInOrderCore orderInStock);
    boolean tryPay(CarPurchaseOrderInStockInOrderCore orderInStock);
    boolean tryReadyForIssue(CarPurchaseOrderInStockInOrderCore orderInStock);
    boolean tryComplete(CarPurchaseOrderInStockInOrderCore orderInStock);
    boolean tryCancel(CarPurchaseOrderInStockInOrderCore orderInStock);
}
