package ru.tkachenko.mapper.carpurchaseorderinstock;

import org.modelmapper.AbstractConverter;
import org.springframework.stereotype.Component;
import ru.tkachenko.mapper.MyMappingException;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.*;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.OrderInStockStatesEnum;

@Component
public class ConverterFromEnumStateToClassStateOrderInStock extends AbstractConverter<OrderInStockStatesEnum, OrderInStockState> {
    @Override
    protected OrderInStockState convert(OrderInStockStatesEnum source) {
        if (source == OrderInStockStatesEnum.PLACED){
            return new PlacedOrderInStockState();
        } else if (source == OrderInStockStatesEnum.MANAGERAPPROVED) {
            return new ManageApprovedOrderInStockState();
        } else if (source == OrderInStockStatesEnum.AWAYTINGPAYMENT) {
            return new AwaytingPaymentOrderInStockState();
        } else if (source == OrderInStockStatesEnum.PAID) {
            return new PaidOrderInStockState();
        } else if (source == OrderInStockStatesEnum.READYFORISSUE) {
            return new ReadyForIssueOrderInStockState();
        } else if (source == OrderInStockStatesEnum.CANCELED) {
            return new CanceledOrderInStockState();
        } else if (source == OrderInStockStatesEnum.COMPLETED) {
            return new CompletedOrderInStockState();
        }
        throw new MyMappingException("невозможное состояние заказа на машину в наличии");

    }
}
