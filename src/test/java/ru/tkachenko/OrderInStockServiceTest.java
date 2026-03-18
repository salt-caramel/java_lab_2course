package ru.tkachenko;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.shaded.org.apache.commons.lang3.tuple.Pair;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.businesslogic.services.*;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationInMemoryRepository;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerInMemoryRepository;
import ru.tkachenko.dataaccess.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockInMemoryRepository;
import ru.tkachenko.dataaccess.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockRepository;
import ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationInMemoryRepository;
import ru.tkachenko.dataaccess.carrepositories.CarInMemoryRepository;
import ru.tkachenko.dataaccess.carsinordersrepositories.CarInOrdersInMemoryRepository;
import ru.tkachenko.dataaccess.clientrepositories.ClientInMemoryRepository;
import ru.tkachenko.dataaccess.clientrepositories.ClientRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailInMemoryRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class OrderInStockServiceTest {
    private CarInMemoryRepository carRepository;
    private DetailInMemoryRepository detailRepository;
    private CarPurchaseOrderInStockRepository carPurchaseOrderInStockRepository;
    private CarDealershipManagerInMemoryRepository carDealershipManagerRepository;
    private CarConfigurationInMemoryRepository carConfigurationRepository;
    private CarInOrdersInMemoryRepository carInOrderRepository;
    private ClientRepository clientRepository;

    private CarPurchaseOrderInStockService carPurchaseOrderInStockService;
    private ConfigurationService configurationService;
    private DetailService detailService;
    private CarService carService;
    private CarDealershipManagerService carDealershipManagerService;
    private ClientService clientService;

    @BeforeEach
    void init(){
        carRepository = new CarInMemoryRepository();
        detailRepository = new DetailInMemoryRepository();
        carPurchaseOrderInStockRepository = new CarPurchaseOrderInStockInMemoryRepository();
        carDealershipManagerRepository = new CarDealershipManagerInMemoryRepository();
        carConfigurationRepository = new CarConfigurationInMemoryRepository();
        carInOrderRepository = new CarInOrdersInMemoryRepository();
        clientRepository = new ClientInMemoryRepository();

        configurationService = new ConfigurationService(carConfigurationRepository, carRepository, detailRepository);
        detailService = new DetailService(detailRepository);
        carService = new CarService(carRepository, detailRepository, carConfigurationRepository);
        carDealershipManagerService = new CarDealershipManagerService(carDealershipManagerRepository);
        carPurchaseOrderInStockService = new CarPurchaseOrderInStockService(carPurchaseOrderInStockRepository, carDealershipManagerRepository,
                carRepository, carInOrderRepository, carConfigurationRepository, detailRepository);
        clientService = new ClientService(clientRepository);
    }


    @Test
    void shouldPlaceOrderInStock(){
        carDealershipManagerService.add();

        UUID clientId = clientService.add().getClientId();

        UUID interiorId = detailService.add("Interior", "Тканевый Graphite","0", new ArrayList<>(List.of(
                Pair.of("BMW", "320i")
        ))).getDetailId();

        UUID transmissionId = detailService.add("Transmission", "Автоматическая 8AT","0", new ArrayList<>(List.of(
                Pair.of("BMW", "320i"),
                Pair.of("BMW", "330i")
        ))).getDetailId();

        UUID rudderId = detailService.add("Rudder", "Спортивный кожаный (Standard)","0", new ArrayList<>(List.of(
                Pair.of("BMW", "320i"),
                Pair.of("BMW", "330i")
        ))).getDetailId();

        UUID wheelsId = detailService.add("Wheels", "17’’ Standard","0", new ArrayList<>(List.of(
                Pair.of("BMW", "320i")
        ))).getDetailId();

        UUID baseConfigurationId = configurationService.addConfiguration(new ArrayList<UUID>(List.of(interiorId, wheelsId, rudderId, transmissionId))).getConfigurationId();

        UUID carFirstId = carService.add("222222", "BMW", "320i", "седан", "бензин",
                222, 1.5, "механическая", "передний", "чёрный", baseConfigurationId, baseConfigurationId).getCarID();

        CarPurchaseOrderInStock order = carPurchaseOrderInStockService.add(clientId, carFirstId);

        assertEquals(new BigDecimal("222222"), order.getPrice().getValue());
    }

}
