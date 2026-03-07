package ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities;

import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCore;

import java.math.BigDecimal;
import java.util.UUID;

public class CarPurchaseOrderWithSpecificConfiguration {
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
    public boolean tryAwaitDelivery( ){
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

    public UUID getOrderWithSpecificConfigurationId(){
        return orderWithSpecificConfiguration.getOrderWithSpecificConfigurationId();
    }

    public UUID getClientId(){
        return orderWithSpecificConfiguration.getClientId();
    }

    public UUID getManagerId(){
        return orderWithSpecificConfiguration.getManagerId();
    }
    public UUID getCarId(){
        return orderWithSpecificConfiguration.getCarId();
    }

    public void setClientId(UUID id){
        orderWithSpecificConfiguration.setClientId(id);
    }

    public void setManagerId(UUID id){
        orderWithSpecificConfiguration.setManagerId(id);
    }
    public void setCarId(UUID id){
        orderWithSpecificConfiguration.setCarId(id);
    }

    public Price getPrice(){
        return orderWithSpecificConfiguration.getPrice();
    }


}
