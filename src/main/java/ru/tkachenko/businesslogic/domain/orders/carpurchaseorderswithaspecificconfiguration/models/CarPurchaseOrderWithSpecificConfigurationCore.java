package ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.OrderWithSpecificConfigurationState;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.PlacedOrderWithSpecificConfigurationState;

import java.util.UUID;

public class CarPurchaseOrderWithSpecificConfigurationCore {
    @Getter
    private UUID orderWithSpecificConfigurationId;
    @Getter
    @Setter
    private UUID clientId;
    @Getter
    @Setter
    private UUID managerId;
    @Getter
    @Setter
    private UUID carId;
    @Getter
    private Price price;
    @Setter
    public OrderWithSpecificConfigurationState state;

    public CarPurchaseOrderWithSpecificConfigurationCore(UUID clientId, UUID carId, UUID carDealershipManager, Price price) throws DomainValidationException {
        this.clientId = clientId;
        this.carId = carId;
        if(!price.isPositiveOrZero()) {throw new DomainValidationException("цена заказа должна быть положительной или равной нулю");}
        this.price = price;
        state = new PlacedOrderWithSpecificConfigurationState();
        orderWithSpecificConfigurationId = UUID.randomUUID();
        managerId = carDealershipManager;
    }
}
