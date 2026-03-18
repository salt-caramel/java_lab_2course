package ru.tkachenko;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.shaded.org.apache.commons.lang3.tuple.Pair;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;
import ru.tkachenko.businesslogic.services.*;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationInMemoryRepository;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerInMemoryRepository;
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

class OrderWithSpecificConfigurationServiceTest {
    private CarInMemoryRepository carRepository;
    private DetailInMemoryRepository detailRepository;
    private CarPurchaseOrderWithSpecificConfigurationInMemoryRepository carOrderWithSpecificConfigurationRepository;
    private CarDealershipManagerInMemoryRepository carDealershipManagerRepository;
    private CarConfigurationInMemoryRepository carConfigurationRepository;
    private CarInOrdersInMemoryRepository carInOrderRepository;
    private ClientRepository clientRepository;

    private CarPurchaseOrderWithSpecificConfigurationService carWithConfigurationsService;
    private ConfigurationService configurationService;
    private DetailService detailService;
    private CarService carService;
    private CarDealershipManagerService  carDealershipManagerService;
    private ClientService clientService;

    @BeforeEach
    void init(){
        CarInMemoryRepository carRepository = new CarInMemoryRepository();
        detailRepository = new DetailInMemoryRepository();
        carOrderWithSpecificConfigurationRepository = new CarPurchaseOrderWithSpecificConfigurationInMemoryRepository();
        carDealershipManagerRepository = new CarDealershipManagerInMemoryRepository();
        carConfigurationRepository = new CarConfigurationInMemoryRepository();
        carInOrderRepository = new CarInOrdersInMemoryRepository();
        clientRepository = new ClientInMemoryRepository();

        carWithConfigurationsService = new CarPurchaseOrderWithSpecificConfigurationService(carOrderWithSpecificConfigurationRepository,
                carDealershipManagerRepository, carRepository, carInOrderRepository, carConfigurationRepository, detailRepository);
        configurationService = new ConfigurationService(carConfigurationRepository, carRepository, detailRepository);
        detailService = new DetailService(detailRepository);
        carService = new CarService(carRepository, detailRepository, carConfigurationRepository);
        carDealershipManagerService = new CarDealershipManagerService(carDealershipManagerRepository);
        clientService = new ClientService(clientRepository);

    }

    @Test
    void shouldPlaceOrderWithSpecificConfiguration() {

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

        UUID wheelsSecondId = detailService.add("Wheels", "19’’ M-Sport","95000", new ArrayList<>(List.of(
                Pair.of("BMW", "320i"),
                Pair.of("BMW", "330i"),
                Pair.of("BMW", "M340i")
                ))).getDetailId();

        UUID rudderSecondId = detailService.add("Rudder", "M-Sport с подогревом","25000", new ArrayList<>(List.of(
                Pair.of("BMW", "320i"),
                Pair.of("BMW", "330i"),
                Pair.of("BMW", "M340i")
        ))).getDetailId();

        UUID interiorSecondId = detailService.add("Interior", "Кожаный Dakota","110000", new ArrayList<>(List.of(
                Pair.of("BMW", "320i"),
                Pair.of("BMW", "330i")
        ))).getDetailId();

        UUID baseConfigurationId = configurationService.addConfiguration(new ArrayList<UUID>(List.of(interiorId, wheelsId, rudderId, transmissionId))).getConfigurationId();

        UUID carFirstId = carService.add("222222", "BMW", "320i", "седан", "бензин",
                222, 1.5, "механическая", "передний", "чёрный", baseConfigurationId, baseConfigurationId).getCarID();

        UUID newConfigurationId = configurationService.startConfiguration(carFirstId).getConfigurationId();
        configurationService.add(newConfigurationId, new ArrayList<>(List.of(rudderSecondId, wheelsSecondId, interiorSecondId)));

        CarPurchaseOrderWithSpecificConfiguration order = carWithConfigurationsService.add(clientId, carFirstId, newConfigurationId);

        assertEquals(new BigDecimal("452222"), order.getPrice().getValue());
    }

    @Test
    void shouldThrowException() {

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

        DomainValidationException exception = Assertions.assertThrows(DomainValidationException.class, () ->
                carWithConfigurationsService.add(clientId, carFirstId, baseConfigurationId));
        Assertions.assertEquals("заявку на автомобиль с кофигурацией нельзя оформлять на автомобиль в наличии", exception.getMessage());
    }

        
}
