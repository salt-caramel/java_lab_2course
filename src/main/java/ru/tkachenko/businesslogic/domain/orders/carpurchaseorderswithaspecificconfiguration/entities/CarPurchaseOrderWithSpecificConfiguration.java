package ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities;

import lombok.Getter;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCore;

public class CarPurchaseOrderWithSpecificConfiguration {
    @Getter
    private CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration;

    public CarPurchaseOrderWithSpecificConfiguration(CarPurchaseOrderWithSpecificConfigurationCore orderWithSpecificConfiguration){
        this.orderWithSpecificConfiguration = orderWithSpecificConfiguration;
    }

    public boolean tryApproveByWarehouse(){
        return orderWithSpecificConfiguration.state.tryApproveByWarehouse(orderWithSpecificConfiguration);
    }
    public boolean tryAwaitPayment(){
        return orderWithSpecificConfiguration.state.tryAwaitPayment(orderWithSpecificConfiguration);
    }
    public boolean tryPay(){
        return orderWithSpecificConfiguration.state.tryPay(orderWithSpecificConfiguration);
    }
    public boolean tryAwaitDelivery(){
        return orderWithSpecificConfiguration.state.tryAwaitDelivery(orderWithSpecificConfiguration);
    }
    public boolean tryReadyForIssue(){
        return orderWithSpecificConfiguration.state.tryReadyForIssue(orderWithSpecificConfiguration);
    }
    public boolean tryComplete(){
        return orderWithSpecificConfiguration.state.tryComplete(orderWithSpecificConfiguration);
    }
    public boolean tryCancel(){
        return orderWithSpecificConfiguration.state.tryCancel(orderWithSpecificConfiguration);
    }


}
