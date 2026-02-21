package ru.tkachenko.businesslogic.services;

import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;
import ru.tkachenko.businesslogic.domain.spareparts.entities.SparePart;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationRepository;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerRepository;
import ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.sparepartrepositories.SparePartRepository;

import java.util.*;
import java.util.stream.Stream;

public class CarPurchaseOrderWithSpecificConfigurationService {
    final CarPurchaseOrderWithSpecificConfigurationRepository carPurchaseOrderWithSpecificConfigurationRepository;
    final CarDealershipManagerRepository carDealershipManagerRepository;
    final CarRepository carRepository;
    final CarConfigurationRepository carConfigurationRepository;
    final SparePartRepository sparePartRepository;

    public CarPurchaseOrderWithSpecificConfigurationService(CarPurchaseOrderWithSpecificConfigurationRepository carPurchaseOrderWithSpecificConfigurationRepository,
                                                            CarDealershipManagerRepository carDealershipManagerRepository,
                                                            CarRepository carRepository, CarConfigurationRepository carConfigurationRepository,
                                                            SparePartRepository sparePartRepository){
        this.carPurchaseOrderWithSpecificConfigurationRepository = carPurchaseOrderWithSpecificConfigurationRepository;
        this.carDealershipManagerRepository = carDealershipManagerRepository;
        this.carRepository = carRepository;
        this.carConfigurationRepository = carConfigurationRepository;
        this.sparePartRepository = sparePartRepository;
    }

    public CarPurchaseOrderWithSpecificConfiguration AddCarPurchaseWithSpecificConfiguration(UUID clientId, UUID carId, UUID configurationId) throws CloneNotSupportedException, DomainValidationException {
        Car carInStock = carRepository.getCarById(carId);
        if(carInStock.getConfigurationId() == configurationId) throw new IllegalArgumentException("заявку на автомобиль с кофигурацией нельзя оформлять на автомобиль в наличии");
        Configuration configuration = carConfigurationRepository.getConfigurationById(configurationId);
        if(configuration.getInteriorOfTheSalonId() == null) throw new DomainValidationException("отсутствует обязательный узел \"Интерьер салона\"");
        if(configuration.getRudderId() == null) throw new DomainValidationException("отсутствует обязательный узел \"Руль\"");
        if(configuration.getWheelsId() == null) throw new DomainValidationException("отсутствует обязательный узел \"Колёса\"");
        if(configuration.getTransmissionId() == null) throw new DomainValidationException("отсутствует обязательный узел \"Трансмиссия\"");

        Car newCar = carInStock.clone();
        newCar.setConfigurationId(configurationId);
        carRepository.add(newCar);
        Collection<CarDealershipManager> managers = carDealershipManagerRepository.getValues();
        Random random = new Random();
        double index = random.nextInt(managers.size());
        Iterator<CarDealershipManager> iterator = managers.iterator();
        for (int i = 0; i < index; ++i) iterator.next();
        UUID managerId = iterator.next().getManagerId();
        double fullPrice = newCar.getPrice()+ Stream.of(sparePartRepository.getById(configuration.getTransmissionId()),
                sparePartRepository.getById(configuration.getRudderId()),
                sparePartRepository.getById(configuration.getWheelsId()),
                sparePartRepository.getById(configuration.getInteriorOfTheSalonId())).mapToDouble(x->x.getPrice()).sum();
        var order = new CarPurchaseOrderWithSpecificConfiguration(clientId, newCar.getCarID(), managerId, fullPrice);
        carPurchaseOrderWithSpecificConfigurationRepository.add(order);
        return order;
    }
}
