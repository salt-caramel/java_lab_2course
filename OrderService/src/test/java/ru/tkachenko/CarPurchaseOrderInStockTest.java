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
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStockInOrder;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockInOrderCore;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.*;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CarPurchaseOrderInStockTest {

    private DetailInOrder wheels;
    private DetailInOrder transmission;
    private DetailInOrder interior;
    private DetailInOrder rudder;
    private ConfigurationInOrder baseConfiguration;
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
                .otherConfiguration(baseConfiguration)
                .build();

    }

    @Test
    void shouldApprovedByManager(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new PlacedOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(PlacedOrderInStockState.class, order.getOrderInStock().state);
        assertTrue(order.tryApproveByManager());
        assertInstanceOf(ManageApprovedOrderInStockState.class, order.getOrderInStock().state);

    }

    @Test
    void shouldBeAwaitingPayment(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new ManageApprovedOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(ManageApprovedOrderInStockState.class, order.getOrderInStock().state);
        assertTrue(order.tryAwaitPayment());
        assertInstanceOf(AwaytingPaymentOrderInStockState.class, order.getOrderInStock().state);

    }

    @Test
    void shouldBePaid(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new AwaytingPaymentOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(AwaytingPaymentOrderInStockState.class, order.getOrderInStock().state);
        assertTrue(order.tryPay());
        assertInstanceOf(PaidOrderInStockState.class, order.getOrderInStock().state);

    }

    @Test
    void shouldBeReadyForIssue(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new PaidOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(PaidOrderInStockState.class, order.getOrderInStock().state);
        assertTrue(order.tryReadyForIssue());
        assertInstanceOf(ReadyForIssueOrderInStockState.class, order.getOrderInStock().state);

    }

    @Test
    void shouldBeCompleted(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new ReadyForIssueOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(ReadyForIssueOrderInStockState.class, order.getOrderInStock().state);
        assertTrue(order.tryComplete());
        assertInstanceOf(CompletedOrderInStockState.class, order.getOrderInStock().state);

    }

    @Test
    void shouldBeCancelAfterPlaced(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new PlacedOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(PlacedOrderInStockState.class, order.getOrderInStock().state);
        assertTrue(order.tryCancel());
        assertInstanceOf(CanceledOrderInStockState.class, order.getOrderInStock().state);

    }

    @Test
    void shouldBeCancelAfterApprovedByManager(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new ManageApprovedOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(ManageApprovedOrderInStockState.class, order.getOrderInStock().state);
        assertTrue(order.tryCancel());
        assertInstanceOf(CanceledOrderInStockState.class, order.getOrderInStock().state);

    }

    @Test
    void shouldBeCancelAfterAwaitingPayment(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new AwaytingPaymentOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(AwaytingPaymentOrderInStockState.class, order.getOrderInStock().state);
        assertTrue(order.tryCancel());
        assertInstanceOf(CanceledOrderInStockState.class, order.getOrderInStock().state);

    }

    @Test
    void shouldNotBeCancelAfterPayment(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new PaidOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(PaidOrderInStockState.class, order.getOrderInStock().state);
        assertFalse(order.tryCancel());
        assertInstanceOf(PaidOrderInStockState.class, order.getOrderInStock().state);

    }

    @Test
    void shouldNotBeCancelAfterReadyForIssue(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new ReadyForIssueOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(ReadyForIssueOrderInStockState.class, order.getOrderInStock().state);
        assertFalse(order.tryCancel());
        assertInstanceOf(ReadyForIssueOrderInStockState.class, order.getOrderInStock().state);

    }

    @Test
    void shouldNotBeCancelAfterComplete(){

        CarPurchaseOrderInStockInOrderCore core = CarPurchaseOrderInStockInOrderCore
                .builder()
                .price(new Price(new BigDecimal(100)))
                .state(new CompletedOrderInStockState())
                .build();
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);

        assertInstanceOf(CompletedOrderInStockState.class, order.getOrderInStock().state);
        assertFalse(order.tryCancel());
        assertInstanceOf(CompletedOrderInStockState.class, order.getOrderInStock().state);

    }

}
