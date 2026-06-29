package ru.tkachenko.dataaccess.entities.assemblycarpurchaseorderwithspecificconfiguration;

import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.*;

public enum AssemblyOrderWithSpecificConfigurationStateEnum {
    ASSEMBLED{
        public AssemblyOrderWithSpecificConfigurationState getStateClass(){
            return new AssembledAssemblyOrderWithSpecificConfigurationState();
        }
    },

    CREATED{
        public AssemblyOrderWithSpecificConfigurationState getStateClass(){
            return new CreatedAssemblyOrderWithSpecificConfigurationState();
        }
    },

    FAIL{
        public AssemblyOrderWithSpecificConfigurationState getStateClass(){
            return new FailedAssemblyOrderWithSpecificConfigurationState();
        }
    };
    public abstract AssemblyOrderWithSpecificConfigurationState getStateClass();
}
