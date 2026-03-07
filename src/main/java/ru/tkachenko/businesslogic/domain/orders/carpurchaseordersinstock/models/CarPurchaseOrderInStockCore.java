package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.OrderInStockState;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.PlacedOrderInStockState;

import java.math.BigDecimal;
import java.util.UUID;

public class CarPurchaseOrderInStockCore {
    @Getter
    private UUID orderInStockId;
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
    public OrderInStockState state;

    public CarPurchaseOrderInStockCore(UUID clientId, UUID carId, UUID carDealershipManager, Price price) throws DomainValidationException {
        this.clientId = clientId;
        this.carId = carId;
        orderInStockId = UUID.randomUUID();
        managerId = carDealershipManager;
        if(!price.isPositiveOrZero()) {throw new DomainValidationException("цена заказа должна быть положительной kb hfdyjq yek.");}
        this.price = price;
        state = new PlacedOrderInStockState();
    }
}
