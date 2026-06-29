package ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.entities;

import lombok.Getter;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.AssemblyOrderWithSpecificConfigurationCore;

public class AssemblyCarPurchaseOrderWithSpecificConfiguration {
    @Getter
    private AssemblyOrderWithSpecificConfigurationCore orderWithSpecificConfiguration;

    public AssemblyCarPurchaseOrderWithSpecificConfiguration(AssemblyOrderWithSpecificConfigurationCore orderWithSpecificConfiguration){
        this.orderWithSpecificConfiguration = orderWithSpecificConfiguration;
    }

    public boolean tryAssemble(){
        return orderWithSpecificConfiguration.state.tryAssemble(orderWithSpecificConfiguration);
    }
    public boolean tryFail(){
        return orderWithSpecificConfiguration.state.tryFail(orderWithSpecificConfiguration);
    }



}
