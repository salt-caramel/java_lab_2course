package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.configurations.entities.CarConfiguration;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCore;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.PlacedOrderWithSpecificConfigurationState;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationCoreEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationEntity;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationCoreRequestDTO;
import ru.tkachenko.dataaccess.repositories.EntityNotFoundException;
import ru.tkachenko.dataaccess.repositories.carconfigurationrepositories.CarConfigurationJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationJpaRepository;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carsinordersrepositories.CarInOrderJpaRepository;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationResponseDTO;
import ru.tkachenko.mapper.car.CarMapper;
import ru.tkachenko.mapper.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationMapper;
import ru.tkachenko.mapper.configuration.ConfigurationMapper;

import java.math.BigDecimal;
import java.util.*;

@Transactional
@Service
public class CarPurchaseOrderWithSpecificConfigurationService {
    final private CarPurchaseOrderWithSpecificConfigurationJpaRepository carPurchaseOrderWithSpecificConfigurationRepository;
    final private CarInStockJpaRepository carRepository;
    final private CarInOrderJpaRepository carInOrdersRepository;
    final private CarConfigurationJpaRepository carConfigurationRepository;

    final private CarMapper carMapper;
    final private CarPurchaseOrderWithSpecificConfigurationMapper orderMapper;
    final private ConfigurationMapper configurationMapper;

    final private Keycloak keycloak;

    @Autowired
    public CarPurchaseOrderWithSpecificConfigurationService(CarPurchaseOrderWithSpecificConfigurationJpaRepository carPurchaseOrderWithSpecificConfigurationRepository,
                                                            CarInStockJpaRepository carRepository,
                                                            CarInOrderJpaRepository carInOrdersRepository,
                                                            CarConfigurationJpaRepository carConfigurationRepository,
                                                            CarMapper carMapper,
                                                            CarPurchaseOrderWithSpecificConfigurationMapper orderMapper,
                                                            ConfigurationMapper configurationMapper,
                                                            Keycloak keycloak){
        this.carPurchaseOrderWithSpecificConfigurationRepository = carPurchaseOrderWithSpecificConfigurationRepository;
        this.carRepository = carRepository;
        this.carInOrdersRepository = carInOrdersRepository;
        this.carConfigurationRepository = carConfigurationRepository;
        this.carMapper = carMapper;
        this.orderMapper = orderMapper;
        this.configurationMapper = configurationMapper;
        this.keycloak = keycloak;
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public CarPurchaseOrderWithSpecificConfigurationResponseDTO add(CarPurchaseOrderWithSpecificConfigurationCoreRequestDTO carPurchaseOrderWithSpecificConfigurationCoreRequestDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();

        UUID clientId;

        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))){
            if (carPurchaseOrderWithSpecificConfigurationCoreRequestDTO.getClientId() == null) {
                if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
                    clientId = UUID.fromString(jwt.getSubject());
                }else{
                    throw new BadRequestException("создание заказа на машину со специальной конфигурацией администратором без id клиента в запросе");
                }
            }
            else {
                clientId = carPurchaseOrderWithSpecificConfigurationCoreRequestDTO.getClientId();
            }
        }else{
            clientId = UUID.fromString(jwt.getSubject());
        }

        ConfigurationEntity newConfigurationEntity = carConfigurationRepository.findById(carPurchaseOrderWithSpecificConfigurationCoreRequestDTO.getSpecificConfigurationId())
                .orElseThrow(()->new EntityNotFoundException("нет конфигурации с таким айди"));
        CarConfiguration newConfiguration = configurationMapper.toDomain(newConfigurationEntity);

        CarInStockEntity carInStockEntity = carRepository.findById(carPurchaseOrderWithSpecificConfigurationCoreRequestDTO.getCarInStockId())
                .orElseThrow(()->new EntityNotFoundException("нет машины с таким айди в наличии"));
        Car carInStock = carMapper.toDomain(carInStockEntity);

        if(carInStock.getBaseConfiguration().getId() == newConfiguration.getId())
            throw new DomainValidationException("заявку на автомобиль с кофигурацией нельзя оформлять на автомобиль в наличии");

        List<UserRepresentation> managers = keycloak
                .realm("myrealm")
                .roles()
                .get("MANAGER")
                .getUserMembers();

        UUID managerId = UUID.fromString(managers.get(new Random().nextInt(managers.size())).getId());

        Car carInOrder = Car.builder()
                .price(carInStock.getPrice())
                .brand(carInStock.getBrand())
                .model(carInStock.getModel())
                .bodywork(carInStock.getBodywork())
                .fuelType(carInStock.getFuelType())
                .enginePower(carInStock.getEnginePower())
                .engineCapacity(carInStock.getEngineCapacity())
                .gearShiftBox(carInStock.getGearShiftBox())
                .vehicleDrive(carInStock.getVehicleDrive())
                .color(carInStock.getColor())
                .otherBaseConfiguration(carInStock.getBaseConfiguration())
                .otherConfiguration(newConfiguration)
                .build();

        CarInOrderEntity carInOrderEntity = carMapper.toCarInOrder(carInOrder);
        carInOrderEntity = carInOrdersRepository.save(carInOrderEntity);
        carInOrder = carMapper.toDomain(carInOrderEntity);

        Price price = new Price(new BigDecimal(0));
        price = price.add(carInOrder.getPrice());
        for (var detail : carInOrder.getConfiguration().getDetails().values()){
            price = price.add(detail.getPrice());
        }

        CarPurchaseOrderWithSpecificConfigurationCore orderCore = CarPurchaseOrderWithSpecificConfigurationCore.builder()
                .clientId(clientId)
                .carInOrder(carInOrder)
                .managerId(managerId)
                .price(price)
                .state(new PlacedOrderWithSpecificConfigurationState())
                .build();

        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderCoreEntity = orderMapper.toEntity(orderCore);
        orderCoreEntity = carPurchaseOrderWithSpecificConfigurationRepository.save(orderCoreEntity);
        orderCore = orderMapper.toDomain(orderCoreEntity);

        return orderMapper.toResponse(orderCore);
    }
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public CarPurchaseOrderWithSpecificConfigurationResponseDTO getCarPurchaseOrderWithSpecificConfiguration(UUID orderId){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity;
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
            UUID clientId = UUID.fromString(jwt.getSubject());
            orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findByIdAndClientId(orderId, clientId)
                    .orElseThrow(() -> new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        }else{
            orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderId)
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        }
        CarPurchaseOrderWithSpecificConfigurationCore orderCore = orderMapper.toDomain(orderEntity);
        return orderMapper.toResponse(orderCore);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public Page<CarPurchaseOrderWithSpecificConfigurationResponseDTO> getAll(Pageable pageable){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))){
            return carPurchaseOrderWithSpecificConfigurationRepository.findAllByClientId(UUID.fromString(jwt.getSubject()), pageable)
                    .map(orderMapper::toDomain).map(orderMapper::toResponse);
        }
        return carPurchaseOrderWithSpecificConfigurationRepository.findAll(pageable)
                .map(orderMapper::toDomain).map(orderMapper::toResponse);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public void deleteOrderWithSpecificConfiguration(UUID id){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
            UUID clientId = UUID.fromString(jwt.getSubject());
            long returnCode = carPurchaseOrderWithSpecificConfigurationRepository.deleteByIdAndClientId(id, clientId);
            if (returnCode == 0){
                throw new AuthorizationException("Клиент не может удалить не свой заказ на машину в наличии");
            }
        }
        carInOrdersRepository.deleteById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public boolean approveByWarehouseAdmin(UUID orderID){
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        CarPurchaseOrderWithSpecificConfigurationCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderWithSpecificConfiguration order = new CarPurchaseOrderWithSpecificConfiguration(core);
        boolean result = order.tryApproveByWarehouse();
        if (!result) return result;
        result = order.tryAwaitPayment();
        if (!result) return result;
        core = order.getOrderWithSpecificConfiguration();
        orderEntity = orderMapper.toEntity(core);
        carPurchaseOrderWithSpecificConfigurationRepository.save(orderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean payment(UUID orderID){
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        CarPurchaseOrderWithSpecificConfigurationCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderWithSpecificConfiguration order = new CarPurchaseOrderWithSpecificConfiguration(core);
        boolean result = order.tryPay();
        if (!result) return result;
        result = order.tryAwaitDelivery();
        if (!result) return result;
        core = order.getOrderWithSpecificConfiguration();
        orderEntity = orderMapper.toEntity(core);
        carPurchaseOrderWithSpecificConfigurationRepository.save(orderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public boolean readyForIssue(UUID orderID){
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        CarPurchaseOrderWithSpecificConfigurationCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderWithSpecificConfiguration order = new CarPurchaseOrderWithSpecificConfiguration(core);
        boolean result = order.tryReadyForIssue();
        if (!result) return result;
        core = order.getOrderWithSpecificConfiguration();
        orderEntity = orderMapper.toEntity(core);
        carPurchaseOrderWithSpecificConfigurationRepository.save(orderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean complete(UUID orderID){
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        CarPurchaseOrderWithSpecificConfigurationCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderWithSpecificConfiguration order = new CarPurchaseOrderWithSpecificConfiguration(core);
        boolean result = order.tryComplete();
        if (!result) return result;
        core = order.getOrderWithSpecificConfiguration();
        orderEntity = orderMapper.toEntity(core);
        carPurchaseOrderWithSpecificConfigurationRepository.save(orderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public boolean cancel(UUID orderID){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity;
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")))
        {
            orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findByIdAndClientId(orderID, UUID.fromString(jwt.getSubject()))
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }else{
            orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderID)
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }
        CarPurchaseOrderWithSpecificConfigurationCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderWithSpecificConfiguration order = new CarPurchaseOrderWithSpecificConfiguration(core);
        boolean result = order.tryCancel();
        if (!result) return result;
        core = order.getOrderWithSpecificConfiguration();
        orderEntity = orderMapper.toEntity(core);
        carPurchaseOrderWithSpecificConfigurationRepository.save(orderEntity);
        return result;
    }
}
