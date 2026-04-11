package ru.tkachenko;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.shaded.org.apache.commons.lang3.tuple.Pair;
import ru.tkachenko.businesslogic.services.*;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.OrderInStockStatesEnum;
import ru.tkachenko.dto.car.CarRequestDTO;
import ru.tkachenko.dto.car.CarResponseDTO;
import ru.tkachenko.dto.cardealershipmanager.CarDealershipManagerRequestDTO;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreRequestDTO;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreResponseDTO;
import ru.tkachenko.dto.client.ClientRequestDTO;
import ru.tkachenko.dto.configuration.ConfigurationRequestDTO;
import ru.tkachenko.dto.details.DetailRequestDTO;
import ru.tkachenko.mapper.car.CarMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Testcontainers
@ActiveProfiles("integrationTest")
public class CarInStockIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private DetailService detailService;
    @Autowired
    private CarInStockService carInStockService;
    @Autowired
    private CarDealershipManagerService carDealershipManagerService;
    @Autowired
    private ClientService clientService;
    @Autowired
    private CarPurchaseOrderInStockService carPurchaseOrderInStockService;


    @Test
    void shouldCreateCar(){
        UUID managerId = carDealershipManagerService.save(CarDealershipManagerRequestDTO
                .builder()
                .name("Андрей")
                .build())
                .getId();

        UUID clientId = clientService.save(ClientRequestDTO
                .builder()
                .name("Ольга")
                .build())
                .getId();

        UUID transmissionId = detailService.add(DetailRequestDTO
                .builder()
                .variant("Автоматическая 8AT")
                .price(new BigDecimal(0))
                .discriminatorValue("Transmission")
                .supportedModels(new ArrayList<>(List.of(Pair.of("BMW", "320i"), Pair.of("BMW", "330i"))))
                .build()).getId();

        UUID interiorId = detailService.add(DetailRequestDTO
                .builder()
                .variant("Тканевый Graphite")
                .price(new BigDecimal(0))
                .discriminatorValue("Interior")
                .supportedModels(new ArrayList<>(List.of(Pair.of("BMW", "320i"))))
                .build()).getId();

        UUID rudderId = detailService.add(DetailRequestDTO
                .builder()
                .variant("Спортивный кожаный (Standard)")
                .price(new BigDecimal(0))
                .discriminatorValue("Rudder")
                .supportedModels(new ArrayList<>(List.of(Pair.of("BMW", "320i"), Pair.of("BMW", "330i"))))
                .build()).getId();

        UUID wheelsId = detailService.add(DetailRequestDTO
                .builder()
                .variant("17’’ Standard")
                .price(new BigDecimal(0))
                .discriminatorValue("Wheels")
                .supportedModels(new ArrayList<>(List.of(Pair.of("BMW", "320i"))))
                .build()).getId();

        UUID configurationId = configurationService
                .save(ConfigurationRequestDTO
                        .builder()
                        .details(new ArrayList<>(List.of(interiorId, wheelsId, rudderId, transmissionId)))
                        .build()).getId();

        CarResponseDTO car = carInStockService.add(CarRequestDTO
                .builder()
                .price(new BigDecimal(222222))
                .brand("BMW")
                .model("320i")
                .bodywork("седан")
                .fuelType("бензин")
                .enginePower(222)
                .engineCapacity(1.5)
                .gearShiftBox("механическая")
                .vehicleDrive("передний")
                .color("чёрный")
                .baseConfigurationId(configurationId)
                .configurationId(configurationId)
                .build());


        assertEquals(new BigDecimal("222222"), car.getPrice());

    }

}
