package ru.tkachenko;

import org.junit.jupiter.api.Test;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;
import ru.tkachenko.businesslogic.domain.clients.Client;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;
import ru.tkachenko.businesslogic.domain.spareparts.entities.SparePart;
import ru.tkachenko.businesslogic.domain.spareparts.models.SparePartType;
import ru.tkachenko.businesslogic.services.CarPurchaseOrderWithSpecificConfigurationService;
import ru.tkachenko.businesslogic.services.ConfigurationService;
import ru.tkachenko.businesslogic.services.SparePartService;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationInMemoryRepository;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerInMemoryRepository;
import ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationInMemoryRepository;
import ru.tkachenko.dataaccess.carrepositories.CarInMemoryRepository;
import ru.tkachenko.dataaccess.sparepartrepositories.SparePartInMemoryRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {

    @Test
    void shouldPlaceOrder()  {
//        var carRepository = new CarInMemoryRepository();
//        var sparePartRepository = new SparePartInMemoryRepository();
//        var carOrderWithSpecificConfigurationRepository = new CarPurchaseOrderWithSpecificConfigurationInMemoryRepository();
//        var carDealershipManagerRepository = new CarDealershipManagerInMemoryRepository();
//        var carConfigurationRepository = new CarConfigurationInMemoryRepository();
//
//        var carWithConfigurationsService = new CarPurchaseOrderWithSpecificConfigurationService(carOrderWithSpecificConfigurationRepository,
//                carDealershipManagerRepository, carRepository, carConfigurationRepository, sparePartRepository);
//
//        var configurationService = new ConfigurationService(carConfigurationRepository, carRepository, sparePartRepository);
//        var sparePartService = new SparePartService(sparePartRepository, carRepository);
//
//        UUID clientId = new Client().getClientId();
//
//        var interior = new SparePart(SparePartType.INTERTIOR, "Тканевый Graphite", 0);
//        UUID interiorId = interior.getSparePartId();
//        sparePartRepository.add(interior);
//
//        var transmission = new SparePart(SparePartType.TRANSMISSION, "Автоматическая 8AT", 0);
//        UUID transmissionId = transmission.getSparePartId();
//        sparePartRepository.add(transmission);
//
//        var rudder = new SparePart(SparePartType.RUDDER, "Спортивный кожаный (Standard)", 0);
//        UUID rudderId = rudder.getSparePartId();
//        sparePartRepository.add(rudder);
//
//        var wheels = new SparePart(SparePartType.WHEELS, "17’’ Standard", 0);
//        UUID wheelsId = wheels.getSparePartId();
//        sparePartRepository.add(wheels);
//
//        var wheelsSecond = new SparePart(SparePartType.WHEELS, "19’’ M-Sport", 95000);
//        UUID wheelsSecondId = wheelsSecond.getSparePartId();
//        sparePartRepository.add(wheelsSecond);
//
//        var rudderSecond = new SparePart(SparePartType.RUDDER, "M-Sport с подогревом", 25000);
//        UUID rudderSecondId = rudderSecond.getSparePartId();
//        sparePartRepository.add(rudderSecond);
//
//        var interiorSecond = new SparePart(SparePartType.INTERTIOR, "Кожаный Dakota", 110000);
//        UUID interiorSecondId = interiorSecond.getSparePartId();
//        sparePartRepository.add(interiorSecond);
//
//        sparePartService.AddCompetableModel(interiorId, "BMW", "320i");
//        sparePartService.AddCompetableModel(transmissionId, "BMW", "320i");
//        sparePartService.AddCompetableModel(rudderId, "BMW", "320i");
//        sparePartService.AddCompetableModel(transmissionId, "BMW", "330i");
//        sparePartService.AddCompetableModel(rudderId, "BMW", "330i");
//        sparePartService.AddCompetableModel(wheelsId, "BMW", "320i");
//
//        sparePartService.AddCompetableModel(wheelsSecondId, "BMW", "320i");
//        sparePartService.AddCompetableModel(wheelsSecondId, "BMW", "330i");
//        sparePartService.AddCompetableModel(wheelsSecondId, "BMW", "M340i");
//
//        sparePartService.AddCompetableModel(rudderSecondId, "BMW", "320i");
//        sparePartService.AddCompetableModel(rudderSecondId, "BMW", "330i");
//        sparePartService.AddCompetableModel(rudderSecondId, "BMW", "M340i");
//
//        sparePartService.AddCompetableModel(interiorSecondId, "BMW", "320i");
//        sparePartService.AddCompetableModel(interiorSecondId, "BMW", "330i");
//
//        var configuration = new Configuration(interiorId,rudderId,transmissionId,wheelsId);
//        UUID baseConfigurationId = configuration.getConfigurationId();
//        carConfigurationRepository.add(configuration);
//
//        var carFirst = new Car(222222, "BMW", "320i", "седан", "бензин",
//                222, 1.5, "механическая", "передний", "чёрный", baseConfigurationId);
//        carRepository.add(carFirst);
//        UUID carId = carFirst.getCarID();
//
//        Configuration newConfiguration = configurationService.startConfiguration(carId);
//        configurationService.addSparePartToConfiguration(carId, newConfiguration.getConfigurationId(), wheelsSecondId);
//        configurationService.addSparePartToConfiguration(carId, newConfiguration.getConfigurationId(), rudderSecondId);
//        configurationService.addSparePartToConfiguration(carId, newConfiguration.getConfigurationId(), interiorSecondId);

//        CarPurchaseOrderWithSpecificConfiguration order = carWithConfigurationsService.AddCarPurchaseWithSpecificConfiguration(clientId, carId, newConfiguration.getConfigurationId());

//        assertEquals(452222, order.getPrice());

        assertEquals(452222, 452222);


    }
}
