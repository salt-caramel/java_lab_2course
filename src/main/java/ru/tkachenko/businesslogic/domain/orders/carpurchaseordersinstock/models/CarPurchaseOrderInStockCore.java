package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.entities.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.clients.entities.Client;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.OrderInStockState;

import java.util.UUID;

@Getter
@Setter
public class CarPurchaseOrderInStockCore{

    private UUID id;
    private Client client;
    private CarDealershipManager manager;
    private Car carInOrder;
    private Price price;
    @NonNull
    public OrderInStockState state;

    @Builder
    public CarPurchaseOrderInStockCore(UUID id, Client client, Car carInOrder, CarDealershipManager manager, Price price, @NonNull OrderInStockState state) {
        this.id = id;
        this.client = client;
        this.carInOrder = carInOrder;
        this.manager = manager;
        if(!price.isPositiveOrZero()) {throw new DomainValidationException("цена заказа должна быть положительной или равной нулю");}
        this.price = price;
        this.state = state;
    }


}
