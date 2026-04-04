package ru.tkachenko;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.entities.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.EngineCapacity;
import ru.tkachenko.businesslogic.domain.cars.models.EnginePower;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.clients.entities.Client;
import ru.tkachenko.businesslogic.domain.configurations.entities.CarConfiguration;
import ru.tkachenko.businesslogic.domain.configurations.services.ConfigurationBuilder;
import ru.tkachenko.businesslogic.domain.details.services.*;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.PlacedOrderInStockState;
import ru.tkachenko.businesslogic.services.*;
import ru.tkachenko.dataaccess.entities.cardealershipmanger.CarDealershipManagerEntity;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dataaccess.entities.client.ClientEntity;
import ru.tkachenko.dataaccess.repositories.cardealermanagerrepositories.CarDealershipManagerJpaRepository;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carsinordersrepositories.CarInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.clientrepositories.ClientJpaRepository;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreRequestDTO;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreResponseDTO;
import ru.tkachenko.mapper.car.CarMapper;
import ru.tkachenko.mapper.cardealershipmanager.CarDealershipManagerMapper;
import ru.tkachenko.mapper.carpurchaseorderinstock.CarPurchaseOrderInStockMapper;
import ru.tkachenko.mapper.client.ClientMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderInStockServiceTest {
    @Mock
    private CarInStockJpaRepository carInStockRepository;
    @Mock
    private CarInOrderJpaRepository carInOrderJpaRepository;
    @Mock
    private CarDealershipManagerJpaRepository carDealershipManagerRepository;
    @Mock
    private ClientJpaRepository clientRepository;
    @Mock
    private CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockJpaRepository;

    @Mock
    private ClientMapper clientMapper;
    @Mock
    private CarMapper carMapper;
    @Mock
    private CarDealershipManagerMapper managerMapper;
    @Mock
    private CarPurchaseOrderInStockMapper carPurchaseOrderInStockMapper;


    @InjectMocks
    private CarPurchaseOrderInStockService carPurchaseOrderInStockService;

    @Test
    void shouldPlaceOrderInStock(){

        Client client = new Client("Владимир");

        CarDealershipManager manager = new CarDealershipManager("Алексей");

        CarConfiguration configuration = new ConfigurationBuilder()
                .withDetail(new DetailBuilder(new TransmissionFactory())
                        .withVariant("Автоматическая 8AT")
                        .withPrice(new Price(new BigDecimal(0)))
                        .withModel("BMW", "320i")
                        .withModel("BMW", "330i")
                        .build())
                .withDetail(new DetailBuilder(new InteriorFactory())
                        .withVariant("Тканевый Graphite")
                        .withPrice(new Price(new BigDecimal(0)))
                        .withModel("BMW", "320i")
                        .build())
                .withDetail(new DetailBuilder(new RudderFactory())
                        .withVariant("Спортивный кожаный (Standard)")
                        .withPrice(new Price(new BigDecimal(0)))
                        .withModel("BMW", "320i")
                        .withModel("BMW", "330i")
                        .build())
                .withDetail(new DetailBuilder(new WheelsFactory())
                        .withVariant("17’’ Standard")
                        .withPrice(new Price(new BigDecimal(0)))
                        .withModel("BMW", "320i")
                        .build())
                .build();

        Car car = Car.builder()
                .price(new Price(new BigDecimal(222222)))
                .brand("BMW")
                .model("320i")
                .bodywork("седан")
                .fuelType("бензин")
                .enginePower(new EnginePower(222))
                .engineCapacity(new EngineCapacity(1.5))
                .gearShiftBox("механическая")
                .vehicleDrive("передний")
                .color("чёрный")
                .otherBaseConfiguration(configuration)
                .otherConfiguration(configuration)
                .build();


        UUID id = UUID.randomUUID();

        ClientEntity clientEntity = new ClientEntity();
        CarDealershipManagerEntity managerEntity = new CarDealershipManagerEntity();
        CarInStockEntity carInStockEntity = new CarInStockEntity();

        CarInOrderEntity carInOrderEntity = new CarInOrderEntity();

        when(clientRepository.findById(id)).thenReturn(Optional.of(clientEntity));
        when(carInStockRepository.findById(id)).thenReturn(Optional.of(carInStockEntity));
        when(carDealershipManagerRepository.findAll()).thenReturn(List.of(managerEntity));

        when(carDealershipManagerRepository.count()).thenReturn(1L);

        when(clientMapper.toDomain(clientEntity)).thenReturn(client);
        when(managerMapper.toDomain(managerEntity)).thenReturn(manager);
        when(carMapper.toDomain(carInStockEntity)).thenReturn(car);

        when(carMapper.toCarInOrder(car)).thenReturn(carInOrderEntity);

        when(carInOrderJpaRepository.save(carInOrderEntity)).thenReturn(carInOrderEntity);

        when(carMapper.toDomain(carInOrderEntity)).thenReturn(car);

        CarPurchaseOrderInStockCoreEntity orderInStockCoreEntity = new CarPurchaseOrderInStockCoreEntity();

        CarPurchaseOrderInStockCore order = CarPurchaseOrderInStockCore
                .builder()
                .carInOrder(car)
                .client(client)
                .manager(manager)
                .price(new Price(new BigDecimal(222222)))
                .state(new PlacedOrderInStockState())
                .build();

        when(carPurchaseOrderInStockMapper.toEntity(any(CarPurchaseOrderInStockCore.class))).thenReturn(orderInStockCoreEntity);
        when(carPurchaseOrderInStockJpaRepository.save(orderInStockCoreEntity)).thenReturn(orderInStockCoreEntity);

        CarPurchaseOrderInStockCoreRequestDTO request = CarPurchaseOrderInStockCoreRequestDTO
                .builder()
                .carId(id)
                .clientId(id)
                .carDealershipManagerId(id)
                .build();

        CarPurchaseOrderInStockCoreResponseDTO response =
                CarPurchaseOrderInStockCoreResponseDTO
                        .builder()
                        .clientId(id)
                        .carDealershipManagerId(id)
                        .carId(id)
                        .price(new BigDecimal(222222))
                        .build();

        when(carPurchaseOrderInStockMapper.toDomain(orderInStockCoreEntity)).thenReturn(order);
        when(carPurchaseOrderInStockMapper.toResponse(order)).thenReturn(response);

        CarPurchaseOrderInStockCoreResponseDTO result = carPurchaseOrderInStockService.add(request);

        assertEquals(new BigDecimal("222222"), result.getPrice());
    }

}
