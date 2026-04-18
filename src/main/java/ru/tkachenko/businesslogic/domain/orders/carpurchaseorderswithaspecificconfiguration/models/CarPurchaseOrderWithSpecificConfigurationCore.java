package ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models;

import lombok.*;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.OrderWithSpecificConfigurationState;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class CarPurchaseOrderWithSpecificConfigurationCore {

    private UUID id;
    private UUID clientId;
    private UUID managerId;
    private Car carInOrder;
    private Price price;
    @NonNull
    public OrderWithSpecificConfigurationState state;

    @Builder
    public CarPurchaseOrderWithSpecificConfigurationCore(UUID id, UUID clientId, Car carInOrder, UUID managerId, Price price, @NonNull OrderWithSpecificConfigurationState state){
        this.id = id;
        this.clientId = clientId;
        this.carInOrder = carInOrder;
        this.managerId = managerId;
        if(!price.isPositiveOrZero()) {throw new DomainValidationException("цена заказа должна быть положительной или равной нулю");}
        this.price = price;
        this.state = state;
    }

}
