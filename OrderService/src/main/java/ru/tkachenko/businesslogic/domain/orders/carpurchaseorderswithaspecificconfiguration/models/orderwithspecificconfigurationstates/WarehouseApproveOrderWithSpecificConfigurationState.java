package ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCoreInOrder;

public class WarehouseApproveOrderWithSpecificConfigurationState implements OrderWithSpecificConfigurationState {
    @Override
    public boolean tryApproveByWarehouse(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryAwaitPayment(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration) {
        orderWithSpecificConfiguration.state = new AwaytingPaymentOrderWithSpecificConfigurationState();
        return true;
    }

    @Override
    public boolean tryPay(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryAwaitDelivery(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryReadyForIssue(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryComplete(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryCancel(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration) {
        orderWithSpecificConfiguration.state = new CanceledOrderWithSpecificConfigurationState();
        return true;
    }
}
