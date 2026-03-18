package ru.tkachenko;

import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.shaded.org.apache.commons.lang3.tuple.Pair;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.IncompatibleComponentException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.cars.models.EngineCapacity;
import ru.tkachenko.businesslogic.domain.cars.models.EnginePower;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.cars.services.CarBuilder;
import ru.tkachenko.businesslogic.domain.details.entities.Interior;
import ru.tkachenko.businesslogic.services.ConfigurationService;
import ru.tkachenko.businesslogic.services.DetailService;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationInMemoryRepository;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationRepository;
import ru.tkachenko.dataaccess.carrepositories.CarInMemoryRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailInMemoryRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailRepository;

import java.math.BigDecimal;
import java.util.*;

public class CarBuilderTest {

    private CarConfigurationRepository carConfigurationRepository;
    private DetailRepository detailRepository;
    private DetailService detailService;
    private ConfigurationService configurationService;
    private CarRepository carRepository;
    private UUID baseConfigurationId;
    private UUID specificConfigurationId;

    @BeforeEach
    void init(){
        carConfigurationRepository = new CarConfigurationInMemoryRepository();
        detailRepository = new DetailInMemoryRepository();
        detailService = new DetailService(detailRepository);
        carRepository = new CarInMemoryRepository();
        configurationService = new ConfigurationService(carConfigurationRepository, carRepository, detailRepository);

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

        baseConfigurationId = configurationService.addConfiguration(new ArrayList<UUID>(List.of(interiorId, wheelsId, rudderId, transmissionId))).getConfigurationId();
        specificConfigurationId = configurationService.addConfiguration(new ArrayList<UUID>(List.of(interiorId, wheelsId, rudderId, transmissionId))).getConfigurationId();
    }


    @Test
    void ShouldBuildCarWithBaseConfiguration(){
        Car car = new CarBuilder(detailRepository, carConfigurationRepository)
                .withPrice(new Price(new BigDecimal("222222")))
                .withBrand("BMW")
                .withModel("320i")
                .withBodywork("седан")
                .withFuelType("бензин")
                .withEnginePower(new EnginePower(222))
                .withEngineCapacity(new EngineCapacity(1.5))
                .withGearShiftBox("механическая")
                .withVehicleDrive("передний")
                .withColor("чёрный").withBaseConfiguration(baseConfigurationId)
                .withConfiguration(baseConfigurationId).build();
        Assert.assertEquals(new Price(new BigDecimal("222222")) , car.getPrice());
    }

    @Test
    void ShouldBuildCarWithSpecificConfiguration() {

        configurationService.add(specificConfigurationId, new ArrayList<>(List.of(detailService.add("Interior", "Спортивный Performance","1000", new ArrayList<>(List.of(
                Pair.of("BMW", "320i")
        ))).getDetailId())));

        Car car = new CarBuilder(detailRepository, carConfigurationRepository)
                .withPrice(new Price(new BigDecimal("222222")))
                .withBrand("BMW")
                .withModel("320i")
                .withBodywork("седан")
                .withFuelType("бензин")
                .withEnginePower(new EnginePower(222))
                .withEngineCapacity(new EngineCapacity(1.5))
                .withGearShiftBox("механическая")
                .withVehicleDrive("передний")
                .withColor("чёрный").withBaseConfiguration(baseConfigurationId)
                .withConfiguration(specificConfigurationId).build();
        Assert.assertEquals(new Price(new BigDecimal("222222")) , car.getPrice());
    }

    @Test
    void ShouldThrowExceptionWithInvalidDetail() {

        configurationService.add(specificConfigurationId, new ArrayList<>(List.of(detailService.add("Interior", "Спортивный Performance","1000", new ArrayList<>(List.of(
                Pair.of("BMW", "330i")
        ))).getDetailId())));


        IncompatibleComponentException exception = Assertions.assertThrows(IncompatibleComponentException.class, () ->
                new CarBuilder(detailRepository, carConfigurationRepository)
                .withPrice(new Price(new BigDecimal("222222")))
                .withBrand("BMW")
                .withModel("320i")
                .withBodywork("седан")
                .withFuelType("бензин")
                .withEnginePower(new EnginePower(222))
                .withEngineCapacity(new EngineCapacity(1.5))
                .withGearShiftBox("механическая")
                .withVehicleDrive("передний")
                .withColor("чёрный").withBaseConfiguration(baseConfigurationId)
                .withConfiguration(specificConfigurationId).build());
        Assertions.assertEquals("деталь Спортивный Performance не совместима с моделью BMW 320i", exception.getMessage());
    }

    @Test
    void ShouldThrowExceptionWithoutOneDetail() {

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

        UUID newSpecificConfigurationId = configurationService.addConfiguration(new ArrayList<UUID>(List.of(wheelsId, rudderId, transmissionId))).getConfigurationId();

        DomainValidationException exception = Assertions.assertThrows(DomainValidationException.class, () ->
                new CarBuilder(detailRepository, carConfigurationRepository)
                        .withPrice(new Price(new BigDecimal("222222")))
                        .withBrand("BMW")
                        .withModel("320i")
                        .withBodywork("седан")
                        .withFuelType("бензин")
                        .withEnginePower(new EnginePower(222))
                        .withEngineCapacity(new EngineCapacity(1.5))
                        .withGearShiftBox("механическая")
                        .withVehicleDrive("передний")
                        .withColor("чёрный").withBaseConfiguration(baseConfigurationId)
                        .withConfiguration(newSpecificConfigurationId).build());
        Assertions.assertEquals("отсутсвует обязательный узел Interior", exception.getMessage());

    }

    @Test
    void ShouldThrowExeptionWitoutModel(){
        DomainValidationException exception = Assertions.assertThrows(DomainValidationException.class, () ->
                new CarBuilder(detailRepository, carConfigurationRepository)
                        .withPrice(new Price(new BigDecimal("222222")))
                        .withBrand("BMW")
                        .withBodywork("седан")
                        .withFuelType("бензин")
                        .withEnginePower(new EnginePower(222))
                        .withEngineCapacity(new EngineCapacity(1.5))
                        .withGearShiftBox("механическая")
                        .withVehicleDrive("передний")
                        .withColor("чёрный").withBaseConfiguration(baseConfigurationId)
                        .withConfiguration(baseConfigurationId).build());
        Assertions.assertEquals("без знания бренда или модели автомобиля нельзя назначить конфигурацию", exception.getMessage());
    }


}
