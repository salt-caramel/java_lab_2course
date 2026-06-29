package ru.tkachenko;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.services.ConfigurationInWarehouseBuilder;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;
import ru.tkachenko.businesslogic.domain.detail.services.*;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CarInWarehouseEntityTest {
    private DetailInWarehouse wheels;
    private DetailInWarehouse transmission;
    private DetailInWarehouse interior;
    private DetailInWarehouse rudder;
    private ConfigurationInWarehouse baseConfiguration;
    private CarInWarehouse carInStock;

    @BeforeEach
    void init(){
        wheels = new DetailInWarehouseBuilder(new WheelsInWarehouseFactory())
                .withVariant("19 M-Sport")
                .withPrice(new Price(new BigDecimal("95000")))
                .withModel("BMW", "320i")
                .withModel("BMW", "330i")
                .build();

        transmission = new DetailInWarehouseBuilder(new TransmissionInWarehouseFactory())
                .withVariant("Автоматическая 8AT")
                .withPrice(new Price(new BigDecimal(0)))
                .withModel("BMW", "320i")
                .build();

        interior = new DetailInWarehouseBuilder(new InteriorInWarehouseFactory())
                .withVariant("1Кожаный Dakota")
                .withPrice(new Price(new BigDecimal("110000")))
                .withModel("BMW", "320i")
                .build();

        rudder = new DetailInWarehouseBuilder(new RudderInWarehouseFactory())
                .withVariant("M-Sport с подогревом")
                .withPrice(new Price(new BigDecimal("25000")))
                .withModel("BMW", "320i")
                .build();

        baseConfiguration = new ConfigurationInWarehouseBuilder()
                .withId(UUID.randomUUID())
                .withDetail(wheels)
                .withDetail(interior)
                .withDetail(transmission)
                .withDetail(rudder)
                .build();

        carInStock = CarInWarehouse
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
                .baseConfiguration(baseConfiguration)
                .reserve(0)
                .remains(0)
                .build();

    }

    @Test
    void shouldBuildCarWithCorrectPrice(){

        CarInWarehouse car = CarInWarehouse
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
                .baseConfiguration(baseConfiguration)
                .reserve(0)
                .remains(0)
                .build();

        assertEquals("BMW", car.getBrand());
        assertEquals("320i", car.getModel());
        assertEquals(new BigDecimal("222222"), car.getPrice().getValue());
        assertEquals(4, car.getBaseConfiguration().getDetails().size());
        assertEquals(0, car.getRemains());
        assertEquals(0, car.getReserve());

    }

    @Test
    void shouldAddRemainsQuantity(){
        assertEquals(0, carInStock.getRemains());
        carInStock.addRemains(5);
        assertEquals(5, carInStock.getRemains());
    }

    @Test
    void shouldReserveCar(){
        carInStock.addRemains(5);
        assertEquals(5, carInStock.getRemains());
        assertTrue(carInStock.reserveCar());
        assertEquals(4, carInStock.getRemains());
        assertEquals(1, carInStock.getReserve());
    }

    @Test
    void shouldNotReserveCar(){
        assertEquals(0, carInStock.getRemains());
        assertFalse(carInStock.reserveCar());
        assertEquals(0, carInStock.getRemains());
        assertEquals(0, carInStock.getReserve());
    }

    @Test
    void shouldGetFromReserve(){
        carInStock.addRemains(5);
        assertEquals(5, carInStock.getRemains());
        assertTrue(carInStock.reserveCar());
        assertEquals(4, carInStock.getRemains());
        assertEquals(1, carInStock.getReserve());
        assertTrue(carInStock.getFromReserve());
        assertEquals(4, carInStock.getRemains());
        assertEquals(0, carInStock.getReserve());
    }

    @Test
    void shouldNotGetFromReserve(){
        carInStock.addRemains(5);
        assertEquals(5, carInStock.getRemains());
        assertEquals(0, carInStock.getReserve());
        assertFalse(carInStock.getFromReserve());
        assertEquals(5, carInStock.getRemains());
        assertEquals(0, carInStock.getReserve());
    }


}
