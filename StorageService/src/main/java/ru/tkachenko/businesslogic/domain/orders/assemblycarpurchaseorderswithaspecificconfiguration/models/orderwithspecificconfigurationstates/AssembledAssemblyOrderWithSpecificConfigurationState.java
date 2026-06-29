package ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates;

import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.AssemblyOrderWithSpecificConfigurationCore;

public class AssembledAssemblyOrderWithSpecificConfigurationState implements AssemblyOrderWithSpecificConfigurationState {

    @Override
    public boolean tryAssemble(AssemblyOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        return false;
    }

    @Override
    public boolean tryFail(AssemblyOrderWithSpecificConfigurationCore orderWithSpecificConfiguration) {
        return false;
    }
}
