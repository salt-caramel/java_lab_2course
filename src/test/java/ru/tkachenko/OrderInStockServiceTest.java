package ru.tkachenko;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.representations.idm.UserRepresentation;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.EngineCapacity;
import ru.tkachenko.businesslogic.domain.cars.models.EnginePower;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.configurations.entities.CarConfiguration;
import ru.tkachenko.businesslogic.domain.configurations.services.ConfigurationBuilder;
import ru.tkachenko.businesslogic.domain.details.services.*;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.PlacedOrderInStockState;
import ru.tkachenko.businesslogic.services.*;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carsinordersrepositories.CarInOrderJpaRepository;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreRequestDTO;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreResponseDTO;
import ru.tkachenko.mapper.car.CarMapper;
import ru.tkachenko.mapper.carpurchaseorderinstock.CarPurchaseOrderInStockMapper;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderInStockServiceTest {
    @Mock
    private CarInStockJpaRepository carInStockRepository;
    @Mock
    private CarInOrderJpaRepository carInOrderJpaRepository;

    @Mock
    private CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockJpaRepository;

    @Mock
    private CarMapper carMapper;

    @Mock
    private CarPurchaseOrderInStockMapper carPurchaseOrderInStockMapper;

    @Mock
    private Keycloak keycloak;

    @InjectMocks
    private CarPurchaseOrderInStockService carPurchaseOrderInStockService;

    @Test
    void shouldPlaceOrderInStock(){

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

        SecurityContext context = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        Jwt jwt = mock(Jwt.class);

        Collection<GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_USER"));

        when(authentication.getAuthorities())
                .thenReturn((Collection) authorities);
        when(authentication.getPrincipal()).thenReturn(jwt);
        when(jwt.getSubject()).thenReturn(UUID.randomUUID().toString());

        when(context.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(context);

        RealmResource realm = mock(RealmResource.class);
        RolesResource roles = mock(RolesResource.class);
        RoleResource role = mock(RoleResource.class);

        UserRepresentation user = new UserRepresentation();
        user.setId(UUID.randomUUID().toString());

        when(keycloak.realm("myrealm")).thenReturn(realm);
        when(realm.roles()).thenReturn(roles);
        when(roles.get("MANAGER")).thenReturn(role);
        when(role.getUserMembers()).thenReturn(List.of(user));

        UUID id = UUID.randomUUID();

        CarInStockEntity carInStockEntity = new CarInStockEntity();

        CarInOrderEntity carInOrderEntity = new CarInOrderEntity();

        when(carMapper.toDomain(carInStockEntity)).thenReturn(car);

        when(carMapper.toCarInOrder(car)).thenReturn(carInOrderEntity);

        when(carInOrderJpaRepository.save(carInOrderEntity)).thenReturn(carInOrderEntity);

        when(carMapper.toDomain(carInOrderEntity)).thenReturn(car);

        CarPurchaseOrderInStockCoreEntity orderInStockCoreEntity = new CarPurchaseOrderInStockCoreEntity();

        CarPurchaseOrderInStockCore order = CarPurchaseOrderInStockCore
                .builder()
                .carInOrder(car)
                .clientId(id)
                .managerId(id)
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
        when(carInStockRepository.findById(id)).thenReturn(Optional.of(carInStockEntity));


        CarPurchaseOrderInStockCoreResponseDTO result = carPurchaseOrderInStockService.add(request);

        assertEquals(new BigDecimal("222222"), result.getPrice());
    }

}
