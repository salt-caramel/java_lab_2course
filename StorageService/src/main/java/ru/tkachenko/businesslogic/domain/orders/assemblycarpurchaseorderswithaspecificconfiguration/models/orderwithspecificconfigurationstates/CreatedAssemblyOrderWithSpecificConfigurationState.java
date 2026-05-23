package ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates;

import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.AssemblyOrderWithSpecificConfigurationCore;

public class CreatedAssemblyOrderWithSpecificConfigurationState implements AssemblyOrderWithSpecificConfigurationState {

    @Override
    public boolean tryAssemble(AssemblyOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        orderWithSpecificConfiguration.state = new AssembledAssemblyOrderWithSpecificConfigurationState();
        return true;
    }

    @Override
    public boolean tryFail(AssemblyOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        orderWithSpecificConfiguration.state = new FailedAssemblyOrderWithSpecificConfigurationState();
        return true;
    }
}
