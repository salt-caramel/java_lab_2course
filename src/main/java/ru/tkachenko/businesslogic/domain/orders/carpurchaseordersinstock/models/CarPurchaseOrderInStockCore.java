package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models;

import lombok.*;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.OrderInStockState;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class CarPurchaseOrderInStockCore{

    private UUID id;
    private UUID clientId;
    private UUID managerId;
    private Car carInOrder;
    private Price price;
    @NonNull
    public OrderInStockState state;

    @Builder
    public CarPurchaseOrderInStockCore(UUID id, UUID clientId, Car carInOrder, UUID managerId, Price price, @NonNull OrderInStockState state) {
        this.id = id;
        this.clientId = clientId;
        this.carInOrder = carInOrder;
        this.managerId = managerId;
        if(!price.isPositiveOrZero()) {throw new DomainValidationException("цена заказа должна быть положительной или равной нулю");}
        this.price = price;
        this.state = state;
    }


}
