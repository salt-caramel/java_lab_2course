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
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.PlacedOrderInStockState;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreRequestDTO;
import ru.tkachenko.dataaccess.repositories.EntityNotFoundException;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carsinordersrepositories.CarInOrderJpaRepository;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreResponseDTO;
import ru.tkachenko.mapper.car.CarMapper;
import ru.tkachenko.mapper.carpurchaseorderinstock.CarPurchaseOrderInStockMapper;

import java.math.BigDecimal;
import java.util.*;

@Transactional
@Service
public class CarPurchaseOrderInStockService {

    final private CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockRepository;
    final private CarInStockJpaRepository carRepository;
    final private CarInOrderJpaRepository carInOrdersRepository;

    final CarMapper carMapper;
    final private CarPurchaseOrderInStockMapper orderMapper;

    final private Keycloak keycloak;

    @Autowired
    public CarPurchaseOrderInStockService(CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockRepository,
                                          CarInStockJpaRepository carRepository,
                                          CarInOrderJpaRepository carInOrdersRepository,
                                          CarMapper carMapper,
                                          CarPurchaseOrderInStockMapper orderMapper,
                                          Keycloak keycloak){
        this.carPurchaseOrderInStockRepository = carPurchaseOrderInStockRepository;
        this.carRepository = carRepository;
        this.carInOrdersRepository = carInOrdersRepository;
        this.carMapper = carMapper;
        this.orderMapper = orderMapper;
        this.keycloak = keycloak;
    }
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public CarPurchaseOrderInStockCoreResponseDTO add(CarPurchaseOrderInStockCoreRequestDTO carPurchaseOrderInStockCoreRequestDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();

        UUID clientId;

        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))){
            if (carPurchaseOrderInStockCoreRequestDTO.getClientId() == null) {
                if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
                    clientId = UUID.fromString(jwt.getSubject());
                }else{
                    throw new BadRequestException("создание заказа на машину в наличии администратором без id клиента в запросе");
                }
            }
            else {
                clientId = carPurchaseOrderInStockCoreRequestDTO.getClientId();
            }
        }else{
            clientId = UUID.fromString(jwt.getSubject());
        }

        CarInStockEntity carInStock = carRepository.findById(carPurchaseOrderInStockCoreRequestDTO.getCarId())
                .orElseThrow(()->new EntityNotFoundException("нет машины с таким айди в наличии"));

        List<UserRepresentation> managers = keycloak
                .realm("myrealm")
                .roles()
                .get("MANAGER")
                .getUserMembers();

        UUID managerId = UUID.fromString(managers.get(new Random().nextInt(managers.size())).getId());

        Car car = carMapper.toDomain(carInStock);
        car.setId(null);
        CarInOrderEntity carInOrderEntity= carMapper.toCarInOrder(car);
        carInOrderEntity = carInOrdersRepository.save(carInOrderEntity);
        car = carMapper.toDomain(carInOrderEntity);

        Price price = new Price(new BigDecimal(0));
        price = price.add(car.getPrice());
        for (var detail : car.getConfiguration().getDetails().values()){
            price = price.add(detail.getPrice());
        }

        CarPurchaseOrderInStockCore orderCore = CarPurchaseOrderInStockCore.builder()
                .id(null)
                .clientId(clientId)
                .carInOrder(car)
                .managerId(managerId)
                .price(price)
                .state(new PlacedOrderInStockState())
                .build();

        CarPurchaseOrderInStockCoreEntity orderCoreEntity = orderMapper.toEntity(orderCore);
        orderCoreEntity = carPurchaseOrderInStockRepository.save(orderCoreEntity);
        orderCore = orderMapper.toDomain(orderCoreEntity);

        return orderMapper.toResponse(orderCore);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public CarPurchaseOrderInStockCoreResponseDTO getById(UUID orderId){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        CarPurchaseOrderInStockCoreEntity orderEntity;
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))){
            UUID clientId = UUID.fromString(jwt.getSubject());
            orderEntity = carPurchaseOrderInStockRepository.findByIdAndClientId(orderId, clientId)
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }else{
            orderEntity = carPurchaseOrderInStockRepository.findById(orderId)
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }
        CarPurchaseOrderInStockCore order = orderMapper.toDomain(orderEntity);
        return orderMapper.toResponse(order);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public Page<CarPurchaseOrderInStockCoreResponseDTO> getAll(Pageable pageable){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))){
            return carPurchaseOrderInStockRepository.findAllByClientId(UUID.fromString(jwt.getSubject()), pageable)
                    .map(orderMapper::toDomain).map(orderMapper::toResponse);
        }
        return carPurchaseOrderInStockRepository.findAll(pageable)
                .map(orderMapper::toDomain).map(orderMapper::toResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteOrderInStock(UUID id){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
            UUID clientId = UUID.fromString(jwt.getSubject());
            long returnCode = carPurchaseOrderInStockRepository.deleteByIdAndClientId(id, clientId);
            if (returnCode == 0){
                throw new AuthorizationException("Клиент не может удалить не свой заказ на машину в наличии");
            }
        }
        carPurchaseOrderInStockRepository.deleteById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean approveByManager(UUID orderID){
        CarPurchaseOrderInStockCoreEntity orderEntity = carPurchaseOrderInStockRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        CarPurchaseOrderInStockCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderInStock order = new CarPurchaseOrderInStock(core);
        boolean result = order.tryApproveByManager();
        if (!result) return result;
        result = order.tryAwaitPayment();
        if (!result) return result;
        core = order.getOrderInStock();
        orderEntity = orderMapper.toEntity(core);
        carPurchaseOrderInStockRepository.save(orderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean payment(UUID orderID){
        CarPurchaseOrderInStockCoreEntity orderEntity = carPurchaseOrderInStockRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        CarPurchaseOrderInStockCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderInStock order = new CarPurchaseOrderInStock(core);
        boolean result = order.tryPay();
        if (!result) return result;
        core = order.getOrderInStock();
        orderEntity = orderMapper.toEntity(core);
        carPurchaseOrderInStockRepository.save(orderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public boolean readyForIssue(UUID orderID){
        CarPurchaseOrderInStockCoreEntity orderEntity = carPurchaseOrderInStockRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        CarPurchaseOrderInStockCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderInStock order = new CarPurchaseOrderInStock(core);
        boolean result = order.tryReadyForIssue();
        if (!result) return result;
        core = order.getOrderInStock();
        orderEntity = orderMapper.toEntity(core);
        carPurchaseOrderInStockRepository.save(orderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean complete(UUID orderID){
        CarPurchaseOrderInStockCoreEntity orderEntity = carPurchaseOrderInStockRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        CarPurchaseOrderInStockCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderInStock order = new CarPurchaseOrderInStock(core);
        boolean result = order.tryComplete();
        if (!result) return result;
        core = order.getOrderInStock();
        orderEntity = orderMapper.toEntity(core);
        carPurchaseOrderInStockRepository.save(orderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public boolean cancel(UUID orderID){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        CarPurchaseOrderInStockCoreEntity orderEntity;
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")))
        {
            orderEntity = carPurchaseOrderInStockRepository.findByIdAndClientId(orderID, UUID.fromString(jwt.getSubject()))
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }else{
            orderEntity = carPurchaseOrderInStockRepository.findById(orderID)
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }
        CarPurchaseOrderInStockCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderInStock order = new CarPurchaseOrderInStock(core);
        boolean result = order.tryCancel();
        if (!result) return result;
        core = order.getOrderInStock();
        orderEntity = orderMapper.toEntity(core);
        carPurchaseOrderInStockRepository.save(orderEntity);
        return result;
    }



}
