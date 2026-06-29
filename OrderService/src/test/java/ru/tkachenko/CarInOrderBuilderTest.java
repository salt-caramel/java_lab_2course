package ru.tkachenko;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.businesslogic.domain.configuration.services.ConfigurationInOrderBuilder;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;
import ru.tkachenko.businesslogic.domain.detail.services.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CarInOrderBuilderTest {
    private DetailInOrder wheels;
    private DetailInOrder transmission;
    private DetailInOrder interior;
    private DetailInOrder rudder;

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

    }

    @Test
    void shouldBuildCarWithCorrectPrice(){

        ConfigurationInOrder configuration = new ConfigurationInOrderBuilder()
                .withDetail(wheels)
                .withDetail(interior)
                .withDetail(transmission)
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
                .otherBaseConfiguration(configuration)
                .otherConfiguration(configuration)
                .build();

        assertEquals("BMW", car.getBrand());
        assertEquals("320i", car.getModel());
        assertEquals(new BigDecimal("222222"), car.getPrice().getValue());

    }



}
