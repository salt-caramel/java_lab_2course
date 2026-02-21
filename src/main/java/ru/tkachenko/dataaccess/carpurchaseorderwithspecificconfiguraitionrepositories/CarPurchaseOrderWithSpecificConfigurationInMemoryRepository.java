package ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class CarPurchaseOrderWithSpecificConfigurationInMemoryRepository implements CarPurchaseOrderWithSpecificConfigurationRepository {

    private HashMap<UUID, CarPurchaseOrderWithSpecificConfiguration> repository = new HashMap<>();

    @Override
    public void add(CarPurchaseOrderWithSpecificConfiguration carOrder) {
        repository.put(carOrder.getOrderWithSpecificConfigurationId(), carOrder);
    }

    @Override
    public CarPurchaseOrderWithSpecificConfiguration getById(UUID orderId) {
        return repository.get(orderId);
    }

    @Override
    public void deleteById(UUID orderId) {
        repository.remove(orderId);
    }

    @Override
    public Collection<CarPurchaseOrderWithSpecificConfiguration> getValues() {
        return repository.values();
    }
}
