package ru.tkachenko.dataaccess.entities.carpurchaseorderinstock;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.*;

public enum OrderInStockStatesEnum {
    PLACED{
        public OrderInStockState getStateClass(){
            return new PlacedOrderInStockState();
        }
    },
    MANAGERAPPROVED{
        public OrderInStockState getStateClass(){
            return new PlacedOrderInStockState();
        }
    },
    AWAYTINGPAYMENT{
        public OrderInStockState getStateClass(){
            return new AwaytingPaymentOrderInStockState();
        }
    },
    PAID{
        public OrderInStockState getStateClass(){
            return new PaidOrderInStockState();
        }
    },
    READYFORISSUE{
        public OrderInStockState getStateClass(){
            return new ReadyForIssueOrderInStockState();
        }
    },
    COMPLETED{
        public OrderInStockState getStateClass(){
            return new CompletedOrderInStockState();
        }
    },
    CANCELED{
        public OrderInStockState getStateClass(){
            return new CanceledOrderInStockState();
        }
    };
    public abstract OrderInStockState getStateClass();
}
