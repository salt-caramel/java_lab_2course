package ru.tkachenko.mapper.carpurchaseorderwithspecificconfiguration;

import org.modelmapper.AbstractConverter;
import org.springframework.stereotype.Component;
import ru.tkachenko.mapper.MyMappingException;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.*;
import ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration.OrderWithSpecificConfigurationStateEnum;

@Component
public class ConverterFromClassStateToEnumStateOrderWithSpecificConfiguration extends AbstractConverter<OrderWithSpecificConfigurationState, OrderWithSpecificConfigurationStateEnum> {
    @Override
    protected OrderWithSpecificConfigurationStateEnum convert(OrderWithSpecificConfigurationState source) {
        if(source instanceof PlacedOrderWithSpecificConfigurationState){
            return OrderWithSpecificConfigurationStateEnum.PLACED;
        }else if(source instanceof WarehouseApproveOrderWithSpecificConfigurationState){
            return OrderWithSpecificConfigurationStateEnum.WAREHOUSEAPPROVED;
        }else if (source instanceof AwaytingPaymentOrderWithSpecificConfigurationState){
            return OrderWithSpecificConfigurationStateEnum.AWAYTINGPAYMENT;
        }else  if (source instanceof PaidOrderWithSpecificConfigurationState){
            return OrderWithSpecificConfigurationStateEnum.PAID;
        }else if(source instanceof AwaytingDeliveryOrderWithSpecificConfigurationState){
            return OrderWithSpecificConfigurationStateEnum.AWAITINGDELIVERY;
        }else if(source instanceof ReadyForIssueOrderWithSpecificConfigurationState){
            return OrderWithSpecificConfigurationStateEnum.READYFORISSUE;
        }else  if(source instanceof CanceledOrderWithSpecificConfigurationState){
            return OrderWithSpecificConfigurationStateEnum.CANCELED;
        }else if(source instanceof CompletedOrderWithSpecificConfigurationState){
            return OrderWithSpecificConfigurationStateEnum.COMPLETED;
        }
        throw new MyMappingException("невозможное состояние заказа на машину со специальной конфигурацией");
    }
}
