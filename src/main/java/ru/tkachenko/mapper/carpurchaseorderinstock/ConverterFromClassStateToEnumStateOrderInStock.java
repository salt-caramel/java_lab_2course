package ru.tkachenko.mapper.carpurchaseorderinstock;

import org.modelmapper.AbstractConverter;
import org.springframework.stereotype.Component;
import ru.tkachenko.mapper.MyMappingException;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.*;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.OrderInStockStatesEnum;

@Component
public class ConverterFromClassStateToEnumStateOrderInStock extends AbstractConverter<OrderInStockState, OrderInStockStatesEnum> {
    @Override
    protected OrderInStockStatesEnum convert(OrderInStockState source) {
        if (source instanceof PlacedOrderInStockState){
            return OrderInStockStatesEnum.PLACED;
        } else if (source instanceof ManageApprovedOrderInStockState) {
            return OrderInStockStatesEnum.MANAGERAPPROVED;
        } else if (source instanceof AwaytingPaymentOrderInStockState) {
            return OrderInStockStatesEnum.AWAYTINGPAYMENT;
        } else if (source instanceof PaidOrderInStockState) {
            return OrderInStockStatesEnum.PAID;
        } else if (source instanceof ReadyForIssueOrderInStockState) {
            return OrderInStockStatesEnum.READYFORISSUE;
        } else if (source instanceof CanceledOrderInStockState) {
            return OrderInStockStatesEnum.CANCELED;
        } else if (source instanceof CompletedOrderInStockState) {
            return OrderInStockStatesEnum.COMPLETED;
        }
        throw new MyMappingException("невозможное состояние заказа на машину в наличии");
    }
}
