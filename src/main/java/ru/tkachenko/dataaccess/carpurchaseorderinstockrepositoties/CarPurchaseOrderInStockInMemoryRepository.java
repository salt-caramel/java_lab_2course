package ru.tkachenko.dataaccess.carpurchaseorderinstockrepositoties;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;

public class CarPurchaseOrderInStockInMemoryRepository implements CarPurchaseOrderInStockRepository {

    private HashMap<UUID, CarPurchaseOrderInStock> repository;

    @Override
    public void add(CarPurchaseOrderInStock order) {
        if (order == null) throw new IllegalArgumentException("заказ на авто в наличии не может быть полем null");
        repository.put(order.getOrderInStockId(), order);
    }

    @Override
    public CarPurchaseOrderInStock getById(UUID orderId) {
        if (!repository.containsKey(orderId)) throw new EntiyNotFoundException("данных по данному заказу на авто в наличии не найдено");
        return repository.get(orderId);
    }

    @Override
    public void deleteById(UUID orderId) {
        repository.remove(orderId);
    }

    @Override
    public Collection<CarPurchaseOrderInStock> getAll() {
        return repository.values();
    }

    @Override
    public void update(CarPurchaseOrderInStock newOrder) throws IllegalArgumentException, EntiyNotFoundException {
        if (newOrder == null) throw new IllegalArgumentException("заказ на авто в наличии не может быть полем null");
        if (!repository.containsKey(newOrder.getOrderInStockId())) throw new EntiyNotFoundException("данных по данному заказу на авто в наличии не найдено");
        repository.put(newOrder.getOrderInStockId(), newOrder);
    }
}
