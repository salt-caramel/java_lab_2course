package ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;

public class CarPurchaseOrderWithSpecificConfigurationInMemoryRepository implements CarPurchaseOrderWithSpecificConfigurationRepository {

    private HashMap<UUID, CarPurchaseOrderWithSpecificConfiguration> repository = new HashMap<>();

    @Override
    public void add(CarPurchaseOrderWithSpecificConfiguration carOrder) {
        if (carOrder == null) throw new IllegalArgumentException("заказ на авто с определённой конфигурацией не может быть полем null");
        repository.put(carOrder.getOrderWithSpecificConfigurationId(), carOrder);
    }

    @Override
    public CarPurchaseOrderWithSpecificConfiguration getById(UUID orderId) {
        if (!repository.containsKey(orderId)) throw new EntiyNotFoundException("данных по заказу на авто с определённой конфигурацией не найдено");
        return repository.get(orderId);
    }

    @Override
    public void deleteById(UUID orderId) {
        repository.remove(orderId);
    }

    @Override
    public Collection<CarPurchaseOrderWithSpecificConfiguration> getAll() {
        return repository.values();
    }

    @Override
    public void update(CarPurchaseOrderWithSpecificConfiguration newCarOrder) {
        if (newCarOrder == null) throw new IllegalArgumentException("заказ на авто с определённой конфигурацией не может быть полем null");
        if (!repository.containsKey(newCarOrder.getOrderWithSpecificConfigurationId())) throw new EntiyNotFoundException("данных по заказу на авто с определённой конфигурацией не найдено");
        repository.put(newCarOrder.getOrderWithSpecificConfigurationId(), newCarOrder);
    }
}
