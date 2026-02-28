package ru.tkachenko;

import org.junit.jupiter.api.Test;
import org.testcontainers.shaded.org.apache.commons.lang3.tuple.Pair;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.clients.Client;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;
import ru.tkachenko.businesslogic.services.*;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationInMemoryRepository;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerInMemoryRepository;
import ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationInMemoryRepository;
import ru.tkachenko.dataaccess.carrepositories.CarInMemoryRepository;
import ru.tkachenko.dataaccess.carsinordersrepositories.CarInOrdersInMemoryRepository;
import ru.tkachenko.dataaccess.clientrepositories.ClientInMemoryRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailInMemoryRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {

    @Test
    void shouldPlaceOrder() {
        var carRepository = new CarInMemoryRepository();
        var detailRepository = new DetailInMemoryRepository();
        var carOrderWithSpecificConfigurationRepository = new CarPurchaseOrderWithSpecificConfigurationInMemoryRepository();
        var carDealershipManagerRepository = new CarDealershipManagerInMemoryRepository();
        var carConfigurationRepository = new CarConfigurationInMemoryRepository();
        var carInOrderRepository = new CarInOrdersInMemoryRepository();

        var carWithConfigurationsService = new CarPurchaseOrderWithSpecificConfigurationService(carOrderWithSpecificConfigurationRepository,
                carDealershipManagerRepository, carRepository, carInOrderRepository, carConfigurationRepository, detailRepository);
        var configurationService = new ConfigurationService(carConfigurationRepository, carRepository, detailRepository);
        var detailService = new DetailService(detailRepository);
        var carService = new CarService(carRepository, detailRepository, carConfigurationRepository);

        CarDealershipManager manager = new CarDealershipManager();
        UUID managerId = manager.getManagerId();
        carDealershipManagerRepository.add(manager);


        UUID interiorId = detailService.addDetail("Interior", "Тканевый Graphite","0", new ArrayList<>(List.of(
                Pair.of("BMW", "320i")
        ))).getDetailId();

        UUID transmissionId = detailService.addDetail("Transmission", "Автоматическая 8AT","0", new ArrayList<>(List.of(
                Pair.of("BMW", "320i"),
                Pair.of("BMW", "330i")
        ))).getDetailId();

        UUID rudderId = detailService.addDetail("Rudder", "Спортивный кожаный (Standard)","0", new ArrayList<>(List.of(
                Pair.of("BMW", "320i"),
                Pair.of("BMW", "330i")
        ))).getDetailId();

        UUID wheelsId = detailService.addDetail("Wheels", "17’’ Standard","0", new ArrayList<>(List.of(
                Pair.of("BMW", "320i")
        ))).getDetailId();

        UUID wheelsSecondId = detailService.addDetail("Wheels", "19’’ M-Sport","95000", new ArrayList<>(List.of(
                Pair.of("BMW", "320i"),
                Pair.of("BMW", "330i"),
                Pair.of("BMW", "M340i")
                ))).getDetailId();

        UUID rudderSecondId = detailService.addDetail("Rudder", "M-Sport с подогревом","25000", new ArrayList<>(List.of(
                Pair.of("BMW", "320i"),
                Pair.of("BMW", "330i"),
                Pair.of("BMW", "M340i")
        ))).getDetailId();

        UUID interiorSecondId = detailService.addDetail("Interior", "Кожаный Dakota","110000", new ArrayList<>(List.of(
                Pair.of("BMW", "320i"),
                Pair.of("BMW", "330i")
        ))).getDetailId();

        UUID baseConfigurationId = configurationService.addConfiguration(new ArrayList<UUID>(List.of(interiorId, wheelsId, rudderId, transmissionId))).getConfigurationId();

        UUID carFirstId = carService.addCar("222222", "BMW", "320i", "седан", "бензин",
                222, 1.5, "механическая", "передний", "чёрный", baseConfigurationId, baseConfigurationId).getCarID();

        UUID newConfigurationId = configurationService.startConfiguration(carFirstId).getConfigurationId();
        configurationService.addDetailsToConfigutation(newConfigurationId, new ArrayList<>(List.of(rudderSecondId, wheelsSecondId, interiorSecondId)));

        CarPurchaseOrderWithSpecificConfiguration order = carWithConfigurationsService.AddCarPurchaseWithSpecificConfiguration(managerId,carFirstId,newConfigurationId);

        assertEquals(new BigDecimal(0), order.getPrice().getValue());
    }


        
}
