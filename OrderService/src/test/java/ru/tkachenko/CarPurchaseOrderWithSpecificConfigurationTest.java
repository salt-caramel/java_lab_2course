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
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.*;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfigurationInOrder;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCoreInOrder;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.*;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CarPurchaseOrderWithSpecificConfigurationTest {

    private DetailInOrder wheels;
    private DetailInOrder transmission;
    private DetailInOrder interior;
    private DetailInOrder rudder;
    private ConfigurationInOrder baseConfiguration;
    private ConfigurationInOrder configuration;
    private CarInOrder car;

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

        DetailInOrder newTransmission = new DetailInOrderBuilder(new TransmissionInOrderFactory())
                .withVariant("Механическая")
                .withPrice(new Price(new BigDecimal(-30000)))
                .withModel("BMW", "320i")
                .build();

        ConfigurationInOrder configuration = new ConfigurationInOrderBuilder()
                .withId(UUID.randomUUID())
                .withDetail(wheels)
                .withDetail(interior)
                .withDetail(newTransmission)
                .withDetail(rudder)
                .build();

        car = CarInOrder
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

    }

    @Test
    void shouldApprovedByWarehouse(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new PlacedOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(PlacedOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertTrue(order.tryApproveByWarehouse());
        assertInstanceOf(WarehouseApproveOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldBeAwaitingPayment(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new WarehouseApproveOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(WarehouseApproveOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertTrue(order.tryAwaitPayment());
        assertInstanceOf(AwaytingPaymentOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldBePaid(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new AwaytingPaymentOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(AwaytingPaymentOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertTrue(order.tryPay());
        assertInstanceOf(PaidOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldBeAwaitingCarDelivery(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new PaidOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(PaidOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertTrue(order.tryAwaitDelivery());
        assertInstanceOf(AwaytingDeliveryOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldBeReadyForIssue(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new AwaytingDeliveryOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(AwaytingDeliveryOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertTrue(order.tryReadyForIssue());
        assertInstanceOf(ReadyForIssueOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldBeCompleted(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new ReadyForIssueOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(ReadyForIssueOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertTrue(order.tryComplete());
        assertInstanceOf(CompletedOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldBeCancelAfterPlaced(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new PlacedOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(PlacedOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertTrue(order.tryCancel());
        assertInstanceOf(CanceledOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldBeCancelAfterApprovedByWarehouse(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new WarehouseApproveOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(WarehouseApproveOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertTrue(order.tryCancel());
        assertInstanceOf(CanceledOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldBeCancelAfterAwaitingPayment(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new AwaytingPaymentOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(AwaytingPaymentOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertTrue(order.tryCancel());
        assertInstanceOf(CanceledOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldNotBeCancelAfterPayment(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new PaidOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(PaidOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertFalse(order.tryCancel());
        assertInstanceOf(PaidOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldNotBeCancelAfterAwaitingCarDelivery(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new AwaytingDeliveryOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(AwaytingDeliveryOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertFalse(order.tryCancel());
        assertInstanceOf(AwaytingDeliveryOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldNotBeCancelAfterReadyForIssue(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new ReadyForIssueOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(ReadyForIssueOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertFalse(order.tryCancel());
        assertInstanceOf(ReadyForIssueOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }

    @Test
    void shouldNotBeCancelAfterComplete(){

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = CarPurchaseOrderWithSpecificConfigurationCoreInOrder
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new CompletedOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);

        assertInstanceOf(CompletedOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);
        assertFalse(order.tryCancel());
        assertInstanceOf(CompletedOrderWithSpecificConfigurationState.class, order.getOrderWithSpecificConfiguration().state);

    }
    
}
