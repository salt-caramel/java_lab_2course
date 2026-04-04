package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.entities.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.clients.entities.Client;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.PlacedOrderInStockState;
import ru.tkachenko.dataaccess.entities.cardealershipmanger.CarDealershipManagerEntity;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dataaccess.entities.client.ClientEntity;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreRequestDTO;
import ru.tkachenko.dataaccess.repositories.EntityNotFoundException;
import ru.tkachenko.dataaccess.repositories.cardealermanagerrepositories.CarDealershipManagerJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carsinordersrepositories.CarInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.clientrepositories.ClientJpaRepository;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreResponseDTO;
import ru.tkachenko.mapper.car.CarMapper;
import ru.tkachenko.mapper.cardealershipmanager.CarDealershipManagerMapper;
import ru.tkachenko.mapper.carpurchaseorderinstock.CarPurchaseOrderInStockMapper;
import ru.tkachenko.mapper.client.ClientMapper;

import java.math.BigDecimal;
import java.util.*;

@Transactional
@Service
public class CarPurchaseOrderInStockService {

    final private CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockRepository;
    final private CarDealershipManagerJpaRepository carDealershipManagerRepository;
    final private CarInStockJpaRepository carRepository;
    final private CarInOrderJpaRepository carInOrdersRepository;
    final private ClientJpaRepository clientRepository;

    final private ClientMapper clientMapper;
    final private CarDealershipManagerMapper managerMapper;
    final CarMapper carMapper;
    final private CarPurchaseOrderInStockMapper orderMapper;

    @Autowired
    public CarPurchaseOrderInStockService(CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockRepository,
                                          CarDealershipManagerJpaRepository carDealershipManagerRepository,
                                          CarInStockJpaRepository carRepository,
                                          CarInOrderJpaRepository carInOrdersRepository,
                                          ClientJpaRepository clientRepository,
                                          ClientMapper clientMapper,
                                          CarDealershipManagerMapper managerMapper,
                                          CarMapper carMapper,
                                          CarPurchaseOrderInStockMapper orderMapper){
        this.carPurchaseOrderInStockRepository = carPurchaseOrderInStockRepository;
        this.carDealershipManagerRepository = carDealershipManagerRepository;
        this.carRepository = carRepository;
        this.carInOrdersRepository = carInOrdersRepository;
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.managerMapper = managerMapper;
        this.carMapper = carMapper;
        this.orderMapper = orderMapper;
    }

    public CarPurchaseOrderInStockCoreResponseDTO add(CarPurchaseOrderInStockCoreRequestDTO carPurchaseOrderInStockCoreRequestDTO) {
        ClientEntity clientEntity = clientRepository.findById(carPurchaseOrderInStockCoreRequestDTO.getClientId())
                .orElseThrow(()->new EntityNotFoundException("нет клиента с таким айди"));
        Client client = clientMapper.toDomain(clientEntity);
        CarInStockEntity carInStock = carRepository.findById(carPurchaseOrderInStockCoreRequestDTO.getCarId())
                .orElseThrow(()->new EntityNotFoundException("нет машины с таким айди в наличии"));
        List<CarDealershipManagerEntity> managersEntity = carDealershipManagerRepository.findAll();
        List<CarDealershipManager> managers = managersEntity.stream()
                .map(managerMapper::toDomain)
                .toList();

        Random random = new Random();
        double index = random.nextLong(carDealershipManagerRepository.count());
        Iterator<CarDealershipManager> iterator = managers.iterator();
        for (int i = 0; i < index; ++i) iterator.next();
        CarDealershipManager manager = iterator.next();

        Car car = carMapper.toDomain(carInStock);
        CarInOrderEntity carInOrderEntity= carMapper.toCarInOrder(car);
        carInOrderEntity = carInOrdersRepository.save(carInOrderEntity);
        car = carMapper.toDomain(carInOrderEntity);

        Price price = new Price(new BigDecimal(0));
        price = price.add(car.getPrice());
        for (var detail : car.getConfiguration().getDetails().values()){
            price = price.add(detail.getPrice());
        }

        CarPurchaseOrderInStockCore orderCore = CarPurchaseOrderInStockCore.builder()
                .client(client)
                .carInOrder(car)
                .manager(manager)
                .price(price)
                .state(new PlacedOrderInStockState())
                .build();

        CarPurchaseOrderInStockCoreEntity orderCoreEntity = orderMapper.toEntity(orderCore);
        orderCoreEntity = carPurchaseOrderInStockRepository.save(orderCoreEntity);
        orderCore = orderMapper.toDomain(orderCoreEntity);

        return orderMapper.toResponse(orderCore);
    }

    public CarPurchaseOrderInStockCoreResponseDTO getById(UUID orderId){
        CarPurchaseOrderInStockCoreEntity orderEntity = carPurchaseOrderInStockRepository.findById(orderId)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        CarPurchaseOrderInStockCore order = orderMapper.toDomain(orderEntity);
        return orderMapper.toResponse(order);
    }

    public void deleteOrderInStock(UUID id){
        carInOrdersRepository.deleteById(id);
    }

}
