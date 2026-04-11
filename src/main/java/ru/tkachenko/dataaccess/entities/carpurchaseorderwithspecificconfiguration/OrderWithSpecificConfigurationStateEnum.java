package ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.*;

public enum OrderWithSpecificConfigurationStateEnum {
    PLACED{
        public OrderWithSpecificConfigurationState getStateClass(){
            return new PlacedOrderWithSpecificConfigurationState();
        }
    },
    WAREHOUSEAPPROVED{
        public OrderWithSpecificConfigurationState getStateClass(){
            return new WarehouseApproveOrderWithSpecificConfigurationState();
        }
    },
    AWAYTINGPAYMENT{
        public OrderWithSpecificConfigurationState getStateClass(){
            return new AwaytingPaymentOrderWithSpecificConfigurationState();
        }
    },
    PAID{
        public OrderWithSpecificConfigurationState getStateClass(){
            return new PaidOrderWithSpecificConfigurationState();
        }
    },
    AWAITINGDELIVERY{
        public OrderWithSpecificConfigurationState getStateClass(){
            return new AwaytingDeliveryOrderWithSpecificConfigurationState();
        }
    },
    READYFORISSUE{
        public OrderWithSpecificConfigurationState getStateClass(){
            return new ReadyForIssueOrderWithSpecificConfigurationState();
        }
    },
    COMPLETED{
        public OrderWithSpecificConfigurationState getStateClass(){
            return new CompletedOrderWithSpecificConfigurationState();
        }
    },
    CANCELED{
        public OrderWithSpecificConfigurationState getStateClass(){
            return new CanceledOrderWithSpecificConfigurationState();
        }
    };
    public abstract OrderWithSpecificConfigurationState getStateClass();
}
