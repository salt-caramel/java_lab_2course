package ru.tkachenko.mapper.carpurchaseorderwithspecificconfiguration;

import org.modelmapper.AbstractConverter;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.*;
import ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration.OrderWithSpecificConfigurationStateEnum;
import ru.tkachenko.mapper.MyMappingException;

@Component
public class ConverterFromEnumStateToClassStateOrderWithSpecificConfiguration extends AbstractConverter<OrderWithSpecificConfigurationStateEnum, OrderWithSpecificConfigurationState> {
    @Override
    protected OrderWithSpecificConfigurationState convert(OrderWithSpecificConfigurationStateEnum source) {
        if (source == OrderWithSpecificConfigurationStateEnum.PLACED){
            return new PlacedOrderWithSpecificConfigurationState();
        } else if (source == OrderWithSpecificConfigurationStateEnum.WAREHOUSEAPPROVED) {
            return new WarehouseApproveOrderWithSpecificConfigurationState();
        } else if (source == OrderWithSpecificConfigurationStateEnum.AWAYTINGPAYMENT) {
            return new AwaytingPaymentOrderWithSpecificConfigurationState();
        } else if (source == OrderWithSpecificConfigurationStateEnum.PAID) {
            return new PaidOrderWithSpecificConfigurationState();
        } else if (source == OrderWithSpecificConfigurationStateEnum.AWAITINGDELIVERY) {
            return new AwaytingDeliveryOrderWithSpecificConfigurationState();
        } else if (source == OrderWithSpecificConfigurationStateEnum.READYFORISSUE) {
            return new ReadyForIssueOrderWithSpecificConfigurationState();
        } else if (source == OrderWithSpecificConfigurationStateEnum.CANCELED) {
            return new CanceledOrderWithSpecificConfigurationState();
        } else if (source == OrderWithSpecificConfigurationStateEnum.COMPLETED) {
            return new CompletedOrderWithSpecificConfigurationState();
        }
        throw new MyMappingException("невозможное состояние заказа на машину со специальной конфигурацией");

    }
}
