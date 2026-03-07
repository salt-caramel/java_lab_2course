package ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCore;

public class WarehouseApproveOrderWithSpecificConfigurationState implements OrderWithSpecificConfigurationState {
    @Override
    public boolean tryApproveByWarehouse(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryAwaitPayment(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        orderWithSpecificConfiguration.setState(new AwaytingPaymentOrderWithSpecificConfigurationState());
        return true;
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
