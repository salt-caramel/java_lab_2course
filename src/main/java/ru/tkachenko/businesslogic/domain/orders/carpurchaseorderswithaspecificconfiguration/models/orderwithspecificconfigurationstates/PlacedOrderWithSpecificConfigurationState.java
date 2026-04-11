package ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCore;
import ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration.OrderWithSpecificConfigurationStateEnum;

public class PlacedOrderWithSpecificConfigurationState implements OrderWithSpecificConfigurationState{
    @Override
    public boolean tryApproveByWarehouse(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        orderWithSpecificConfiguration.state = new WarehouseApproveOrderWithSpecificConfigurationState();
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
        orderWithSpecificConfiguration.state = new CanceledOrderWithSpecificConfigurationState();
        return true;
    }
}
