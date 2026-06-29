package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models;

import lombok.*;
import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.OrderInStockState;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class CarPurchaseOrderInStockInOrderCore {

    private UUID id;
    private UUID clientId;
    private UUID managerId;
    private UUID carInStockId;
    private CarInOrder carInOrder;
    private Price price;
    @NonNull
    public OrderInStockState state;

    @Builder
    public CarPurchaseOrderInStockInOrderCore(UUID id, UUID clientId, CarInOrder carInOrder, UUID managerId, UUID carInStockId, Price price, @NonNull OrderInStockState state) {
        this.id = id;
        this.clientId = clientId;
        this.carInOrder = carInOrder;
        this.managerId = managerId;
        this.carInStockId = carInStockId;
        if(!price.isPositiveOrZero()) {throw new DomainValidationException("цена заказа должна быть положительной или равной нулю");}
        this.price = price;
        this.state = state;
    }


}
