package ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCoreInOrder;

public class AwaytingPaymentOrderWithSpecificConfigurationState implements OrderWithSpecificConfigurationState{
    @Override
    public boolean tryApproveByWarehouse(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryAwaitPayment(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryPay(CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderWithSpecificConfiguration) {
        orderWithSpecificConfiguration.state = new PaidOrderWithSpecificConfigurationState();
        return true;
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
