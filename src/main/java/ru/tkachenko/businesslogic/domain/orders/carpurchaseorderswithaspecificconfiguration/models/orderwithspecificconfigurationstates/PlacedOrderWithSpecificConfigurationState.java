package ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.CanceledOrderInStockState;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCore;

public class PlacedOrderWithSpecificConfigurationState implements OrderWithSpecificConfigurationState{
    @Override
    public boolean tryApproveByWarehouse(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        orderWithSpecificConfiguration.setState(new WarehouseApproveOrderWithSpecificConfigurationState());
        return true;
    }

    @Override
    public boolean tryAwaitPayment(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryPay(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryAwaitDelivery(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryReadyForIssue(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryComplete(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryCancel(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        orderWithSpecificConfiguration.setState(new CanceledOrderWithSpecificConfigurationState());
        return true;
    }
}
