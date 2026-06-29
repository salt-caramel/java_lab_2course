package ru.tkachenko;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.IncompatibleComponentException;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.businesslogic.domain.configuration.services.ConfigurationInOrderBuilder;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;
import ru.tkachenko.businesslogic.domain.detail.services.*;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CarInOrderBuilderTest {
    private DetailInOrder wheels;
    private DetailInOrder transmission;
    private DetailInOrder interior;
    private DetailInOrder rudder;
    private ConfigurationInOrder baseConfiguration;

    @BeforeEach
    void init(){
        wheels = new DetailInOrderBuilder(new WheelsInOrderFactory())
                .withVariant("19 M-Sport")
                .withPrice(new Price(new BigDecimal("95000")))
                .withModel("BMW", "320i")
                .withModel("BMW", "330i")
                .build();

        transmission = new DetailInOrderBuilder(new TransmissionInOrderFactory())
                .withVariant("Автоматическая 8AT")
                .withPrice(new Price(new BigDecimal(0)))
                .withModel("BMW", "320i")
                .build();

        interior = new DetailInOrderBuilder(new InteriorInOrderFactory())
                .withVariant("1Кожаный Dakota")
                .withPrice(new Price(new BigDecimal("110000")))
                .withModel("BMW", "320i")
                .build();

        rudder = new DetailInOrderBuilder(new RudderInOrderFactory())
                .withVariant("M-Sport с подогревом")
                .withPrice(new Price(new BigDecimal("25000")))
                .withModel("BMW", "320i")
                .build();

        baseConfiguration = new ConfigurationInOrderBuilder()
                .withId(UUID.randomUUID())
                .withDetail(wheels)
                .withDetail(interior)
                .withDetail(transmission)
                .withDetail(rudder)
                .build();

    }

    @Test
    void shouldBuildCarWithCorrectPrice(){

        CarInOrder car = CarInOrder
                .builder()
                .price(new Price(new BigDecimal("222222")))
                .brand("BMW")
                .model("320i")
                .bodywork("седан")
                .fuelType("бензин")
                .enginePower(new EnginePower(222))
                .engineCapacity(new EngineCapacity(1.5))
                .gearShiftBox("автомат")
                .vehicleDrive("полный")
                .color("чёрный")
                .otherBaseConfiguration(baseConfiguration)
                .otherConfiguration(baseConfiguration)
                .build();

        assertEquals("BMW", car.getBrand());
        assertEquals("320i", car.getModel());
        assertEquals(new BigDecimal("222222"), car.getPrice().getValue());
        assertEquals(4, car.getConfiguration().getDetails().size());

    }

    @Test
    void shouldBuildCarWithSpecificConfigurationAndCorrectPrice(){


        DetailInOrder newTransmission = new DetailInOrderBuilder(new TransmissionInOrderFactory())
                .withVariant("Механическая 6МТ")
                .withPrice(new Price(new BigDecimal(-30000)))
                .withModel("BMW", "320i")
                .withModel("BMW", "330i")
                .build();

        ConfigurationInOrder configuration = new ConfigurationInOrderBuilder()
                .withId(UUID.randomUUID())
                .withDetail(wheels)
                .withDetail(interior)
                .withDetail(newTransmission)
                .withDetail(rudder)
                .build();

        CarInOrder car = CarInOrder
                .builder()
                .price(new Price(new BigDecimal("222222")))
                .brand("BMW")
                .model("320i")
                .bodywork("седан")
                .fuelType("бензин")
                .enginePower(new EnginePower(222))
                .engineCapacity(new EngineCapacity(1.5))
                .gearShiftBox("автомат")
                .vehicleDrive("полный")
                .color("чёрный")
                .otherBaseConfiguration(baseConfiguration)
                .otherConfiguration(configuration)
                .build();

        assertEquals("BMW", car.getBrand());
        assertEquals("320i", car.getModel());
        assertEquals(new BigDecimal("222222"), car.getPrice().getValue());
        assertEquals(4, car.getConfiguration().getDetails().size());
        assertTrue(car.getConfiguration().getDetails().containsValue(newTransmission));

    }

    @Test
    void ShouldReturnDomainValidationExceptionWithoutBrand(){

        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> CarInOrder
                .builder()
                .price(new Price(new BigDecimal("222222")))
                .otherBaseConfiguration(baseConfiguration)
                .otherConfiguration(baseConfiguration)
                .build()
                );

        assertNotNull(exception);
        assertEquals("без знания бренда или модели автомобиля нельзя назначить конфигурацию",
                exception.getMessage());

    }

    @Test
    void ShouldReturnIncompatibleComponentExceptionWithDetailWithAnotherBrand(){
        DetailInOrder newTransmission = new DetailInOrderBuilder(new TransmissionInOrderFactory())
                .withVariant("Механическая")
                .withPrice(new Price(new BigDecimal(-30000)))
                .withModel("Toyota", "Probox")
                .build();

        ConfigurationInOrder configuration = new ConfigurationInOrderBuilder()
                .withId(UUID.randomUUID())
                .withDetail(wheels)
                .withDetail(interior)
                .withDetail(newTransmission)
                .withDetail(rudder)
                .build();

        IncompatibleComponentException exception =  assertThrows(
                IncompatibleComponentException.class,
                () -> CarInOrder
                .builder()
                .price(new Price(new BigDecimal("222222")))
                .brand("BMW")
                .model("320i")
                .bodywork("седан")
                .fuelType("бензин")
                .enginePower(new EnginePower(222))
                .engineCapacity(new EngineCapacity(1.5))
                .gearShiftBox("автомат")
                .vehicleDrive("полный")
                .color("чёрный")
                .otherBaseConfiguration(baseConfiguration)
                .otherConfiguration(configuration)
                .build());

        assertNotNull(exception);
        assertEquals("деталь " + newTransmission.getVariant() +  " не совместима с брендом BMW",
                exception.getMessage());

    }

    @Test
    void ShouldReturnIncompatibleComponentExceptionWithDetailWithAnotherModel(){
        DetailInOrder newTransmission = new DetailInOrderBuilder(new TransmissionInOrderFactory())
                .withVariant("Механическая")
                .withPrice(new Price(new BigDecimal(-30000)))
                .withModel("BMW", "330i")
                .build();

        ConfigurationInOrder configuration = new ConfigurationInOrderBuilder()
                .withId(UUID.randomUUID())
                .withDetail(wheels)
                .withDetail(interior)
                .withDetail(newTransmission)
                .withDetail(rudder)
                .build();

        IncompatibleComponentException exception =  assertThrows(
                IncompatibleComponentException.class,
                () -> CarInOrder
                        .builder()
                        .price(new Price(new BigDecimal("222222")))
                        .brand("BMW")
                        .model("320i")
                        .bodywork("седан")
                        .fuelType("бензин")
                        .enginePower(new EnginePower(222))
                        .engineCapacity(new EngineCapacity(1.5))
                        .gearShiftBox("автомат")
                        .vehicleDrive("полный")
                        .color("чёрный")
                        .otherBaseConfiguration(baseConfiguration)
                        .otherConfiguration(configuration)
                        .build());

        assertNotNull(exception);
        assertEquals("деталь " + newTransmission.getVariant() +  " не совместима с моделью BMW 320i",
                exception.getMessage());

    }


    @Test
    void ShouldDomainValidationExceptionWithConfigurationWithLotsOfDetails(){

        ConfigurationInOrder configuration = new ConfigurationInOrderBuilder()
                .withId(UUID.randomUUID())
                .withDetail(wheels)
                .withDetail(interior)
                .withDetail(rudder)
                .build();

        DomainValidationException exception =  assertThrows(
                DomainValidationException.class,
                () -> CarInOrder
                        .builder()
                        .price(new Price(new BigDecimal("222222")))
                        .brand("BMW")
                        .model("320i")
                        .bodywork("седан")
                        .fuelType("бензин")
                        .enginePower(new EnginePower(222))
                        .engineCapacity(new EngineCapacity(1.5))
                        .gearShiftBox("автомат")
                        .vehicleDrive("полный")
                        .color("чёрный")
                        .otherBaseConfiguration(configuration)
                        .otherConfiguration(baseConfiguration)
                        .build());

        assertNotNull(exception);
        assertEquals("Данная конфигурация имеет детали, которые не поддерживает данная машина",
                exception.getMessage());

    }

    @Test
    void ShouldDomainValidationExceptionWithConfigurationWithoutTransmission(){

        ConfigurationInOrder configuration = new ConfigurationInOrderBuilder()
                .withId(UUID.randomUUID())
                .withDetail(wheels)
                .withDetail(interior)
                .withDetail(rudder)
                .build();

        DomainValidationException exception =  assertThrows(
                DomainValidationException.class,
                () -> CarInOrder
                        .builder()
                        .price(new Price(new BigDecimal("222222")))
                        .brand("BMW")
                        .model("320i")
                        .bodywork("седан")
                        .fuelType("бензин")
                        .enginePower(new EnginePower(222))
                        .engineCapacity(new EngineCapacity(1.5))
                        .gearShiftBox("автомат")
                        .vehicleDrive("полный")
                        .color("чёрный")
                        .otherBaseConfiguration(baseConfiguration)
                        .otherConfiguration(configuration)
                        .build());

        assertNotNull(exception);
        assertEquals("отсутсвует обязательный узел "+transmission.getClass(),
                exception.getMessage());

    }




}
