package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.entities.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.configurations.entities.CarConfiguration;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.clients.entities.Client;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCore;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.PlacedOrderWithSpecificConfigurationState;
import ru.tkachenko.dataaccess.entities.cardealershipmanger.CarDealershipManagerEntity;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationCoreEntity;
import ru.tkachenko.dataaccess.entities.client.ClientEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationEntity;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationCoreRequestDTO;
import ru.tkachenko.dataaccess.repositories.EntityNotFoundException;
import ru.tkachenko.dataaccess.repositories.carconfigurationrepositories.CarConfigurationJpaRepository;
import ru.tkachenko.dataaccess.repositories.cardealermanagerrepositories.CarDealershipManagerJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationJpaRepository;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carsinordersrepositories.CarInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.clientrepositories.ClientJpaRepository;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationResponseDTO;
import ru.tkachenko.mapper.car.CarMapper;
import ru.tkachenko.mapper.cardealershipmanager.CarDealershipManagerMapper;
import ru.tkachenko.mapper.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationMapper;
import ru.tkachenko.mapper.client.ClientMapper;
import ru.tkachenko.mapper.configuration.ConfigurationMapper;

import java.math.BigDecimal;
import java.util.*;

@Transactional
@Service
public class CarPurchaseOrderWithSpecificConfigurationService {
    final private CarPurchaseOrderWithSpecificConfigurationJpaRepository carPurchaseOrderWithSpecificConfigurationRepository;
    final private CarDealershipManagerJpaRepository carDealershipManagerRepository;
    final private CarInStockJpaRepository carRepository;
    final private CarInOrderJpaRepository carInOrdersRepository;
    final private ClientJpaRepository clientRepository;
    final private CarConfigurationJpaRepository carConfigurationRepository;

    final private ClientMapper clientMapper;
    final private CarDealershipManagerMapper managerMapper;
    final private CarMapper carMapper;
    final private CarPurchaseOrderWithSpecificConfigurationMapper orderMapper;
    final private ConfigurationMapper configurationMapper;

    @Autowired
    public CarPurchaseOrderWithSpecificConfigurationService(CarPurchaseOrderWithSpecificConfigurationJpaRepository carPurchaseOrderWithSpecificConfigurationRepository,
                                                            CarDealershipManagerJpaRepository carDealershipManagerRepository,
                                                            CarInStockJpaRepository carRepository,
                                                            CarInOrderJpaRepository carInOrdersRepository,
                                                            ClientJpaRepository clientRepository,
                                                            CarConfigurationJpaRepository carConfigurationRepository,
                                                            ClientMapper clientMapper,
                                                            CarDealershipManagerMapper managerMapper,
                                                            CarMapper carMapper,
                                                            CarPurchaseOrderWithSpecificConfigurationMapper orderMapper,
                                                            ConfigurationMapper configurationMapper){
        this.carPurchaseOrderWithSpecificConfigurationRepository = carPurchaseOrderWithSpecificConfigurationRepository;
        this.carDealershipManagerRepository = carDealershipManagerRepository;
        this.carRepository = carRepository;
        this.carInOrdersRepository = carInOrdersRepository;
        this.clientRepository = clientRepository;
        this.carConfigurationRepository = carConfigurationRepository;
        this.clientMapper = clientMapper;
        this.managerMapper = managerMapper;
        this.carMapper = carMapper;
        this.orderMapper = orderMapper;
        this.configurationMapper = configurationMapper;
    }


    public CarPurchaseOrderWithSpecificConfigurationResponseDTO add(CarPurchaseOrderWithSpecificConfigurationCoreRequestDTO carPurchaseOrderWithSpecificConfigurationCoreRequestDTO) {
        ClientEntity clientEntity = clientRepository.findById(carPurchaseOrderWithSpecificConfigurationCoreRequestDTO.getClientId())
                .orElseThrow(()->new EntityNotFoundException("нет клиента с таким айди"));
        Client client = clientMapper.toDomain(clientEntity);

        ConfigurationEntity newConfigurationEntity = carConfigurationRepository.findById(carPurchaseOrderWithSpecificConfigurationCoreRequestDTO.getSpecificConfigurationId())
                .orElseThrow(()->new EntityNotFoundException("нет конфигурации с таким айди"));
        CarConfiguration newConfiguration = configurationMapper.toDomain(newConfigurationEntity);

        CarInStockEntity carInStockEntity = carRepository.findById(carPurchaseOrderWithSpecificConfigurationCoreRequestDTO.getCarInStockId())
                .orElseThrow(()->new EntityNotFoundException("нет машины с таким айди в наличии"));
        Car carInStock = carMapper.toDomain(carInStockEntity);

        if(carInStock.getBaseConfiguration().getId() == newConfiguration.getId())
            throw new DomainValidationException("заявку на автомобиль с кофигурацией нельзя оформлять на автомобиль в наличии");

        List<CarDealershipManagerEntity> managersEntity = carDealershipManagerRepository.findAll();
        List<CarDealershipManager> managers = managersEntity.stream()
                .map(managerMapper::toDomain)
                .toList();

        Random random = new Random();
        double index = random.nextLong(carDealershipManagerRepository.count());
        Iterator<CarDealershipManager> iterator = managers.iterator();
        for (int i = 0; i < index; ++i) iterator.next();
        CarDealershipManager manager = iterator.next();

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
                .client(client)
                .carInOrder(carInOrder)
                .manager(manager)
                .price(price)
                .state(new PlacedOrderWithSpecificConfigurationState())
                .build();
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderCoreEntity = orderMapper.toEntity(orderCore);
        orderCoreEntity = carPurchaseOrderWithSpecificConfigurationRepository.save(orderCoreEntity);
        orderCore = orderMapper.toDomain(orderCoreEntity);

        return orderMapper.toResponse(orderCore);
    }

    public CarPurchaseOrderWithSpecificConfigurationResponseDTO getCarPurchaseOrderWithSpecificConfiguration(UUID orderId){
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderId)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        CarPurchaseOrderWithSpecificConfigurationCore orderCore = orderMapper.toDomain(orderEntity);
        return orderMapper.toResponse(orderCore);
    }

    public void deleteOrderWithSpecificConfiguration(UUID id){
        carPurchaseOrderWithSpecificConfigurationRepository.deleteById(id);
    }
}
