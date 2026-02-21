package ru.tkachenko;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;
import ru.tkachenko.businesslogic.domain.clients.Client;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;
import ru.tkachenko.businesslogic.domain.details.models.DetailType;
import ru.tkachenko.businesslogic.services.CarPurchaseOrderWithSpecificConfigurationService;
import ru.tkachenko.businesslogic.services.ConfigurationService;
import ru.tkachenko.businesslogic.services.DetailService;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationInMemoryRepository;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerInMemoryRepository;
import ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationInMemoryRepository;
import ru.tkachenko.dataaccess.carrepositories.CarInMemoryRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailInMemoryRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {

    @Test
    void shouldPlaceOrder() throws CloneNotSupportedException, DomainValidationException {
        var carRepository = new CarInMemoryRepository();
        var detailRepository = new DetailInMemoryRepository();
        var carOrderWithSpecificConfigurationRepository = new CarPurchaseOrderWithSpecificConfigurationInMemoryRepository();
        var carDealershipManagerRepository = new CarDealershipManagerInMemoryRepository();
        var carConfigurationRepository = new CarConfigurationInMemoryRepository();

        var carWithConfigurationsService = new CarPurchaseOrderWithSpecificConfigurationService(carOrderWithSpecificConfigurationRepository,
                carDealershipManagerRepository, carRepository, carConfigurationRepository, detailRepository);

        var configurationService = new ConfigurationService(carConfigurationRepository, carRepository, detailRepository);
        var detailService = new DetailService(detailRepository, carRepository);

        carDealershipManagerRepository.add(new CarDealershipManager());

        UUID clientId = new Client().getClientId();

        var interior = new Detail(DetailType.INTERTIOR, "Тканевый Graphite", 0);
        UUID interiorId = interior.getDetailId();
        detailRepository.add(interior);

        var transmission = new Detail(DetailType.TRANSMISSION, "Автоматическая 8AT", 0);
        UUID transmissionId = transmission.getDetailId();
        detailRepository.add(transmission);

        var rudder = new Detail(DetailType.RUDDER, "Спортивный кожаный (Standard)", 0);
        UUID rudderId = rudder.getDetailId();
        detailRepository.add(rudder);

        var wheels = new Detail(DetailType.WHEELS, "17’’ Standard", 0);
        UUID wheelsId = wheels.getDetailId();
        detailRepository.add(wheels);

        var wheelsSecond = new Detail(DetailType.WHEELS, "19’’ M-Sport", 95000);
        UUID wheelsSecondId = wheelsSecond.getDetailId();
        detailRepository.add(wheelsSecond);

        var rudderSecond = new Detail(DetailType.RUDDER, "M-Sport с подогревом", 25000);
        UUID rudderSecondId = rudderSecond.getDetailId();
        detailRepository.add(rudderSecond);

        var interiorSecond = new Detail(DetailType.INTERTIOR, "Кожаный Dakota", 110000);
        UUID interiorSecondId = interiorSecond.getDetailId();
        detailRepository.add(interiorSecond);

        detailService.AddCompetableModel(interiorId, "BMW", "320i");
        detailService.AddCompetableModel(transmissionId, "BMW", "320i");
        detailService.AddCompetableModel(rudderId, "BMW", "320i");
        detailService.AddCompetableModel(transmissionId, "BMW", "330i");
        detailService.AddCompetableModel(rudderId, "BMW", "330i");
        detailService.AddCompetableModel(wheelsId, "BMW", "320i");

        detailService.AddCompetableModel(wheelsSecondId, "BMW", "320i");
        detailService.AddCompetableModel(wheelsSecondId, "BMW", "330i");
        detailService.AddCompetableModel(wheelsSecondId, "BMW", "M340i");

        detailService.AddCompetableModel(rudderSecondId, "BMW", "320i");
        detailService.AddCompetableModel(rudderSecondId, "BMW", "330i");
        detailService.AddCompetableModel(rudderSecondId, "BMW", "M340i");

        detailService.AddCompetableModel(interiorSecondId, "BMW", "320i");
        detailService.AddCompetableModel(interiorSecondId, "BMW", "330i");

        var configuration = new Configuration(interiorId,rudderId,transmissionId,wheelsId);
        UUID baseConfigurationId = configuration.getConfigurationId();
        carConfigurationRepository.add(configuration);

        var carFirst = new Car(222222, "BMW", "320i", "седан", "бензин",
                222, 1.5, "механическая", "передний", "чёрный", baseConfigurationId);
        carRepository.add(carFirst);
        UUID carId = carFirst.getCarID();

        Configuration newConfiguration = configurationService.startConfiguration(carId);
        configurationService.addDetailToConfiguration(carId, newConfiguration.getConfigurationId(), wheelsSecondId);
        configurationService.addDetailToConfiguration(carId, newConfiguration.getConfigurationId(), rudderSecondId);
        configurationService.addDetailToConfiguration(carId, newConfiguration.getConfigurationId(), interiorSecondId);

        CarPurchaseOrderWithSpecificConfiguration order = carWithConfigurationsService.AddCarPurchaseWithSpecificConfiguration(clientId, carId, newConfiguration.getConfigurationId());

        assertEquals(452222, order.getPrice());
    }


    @Test
    void shouldCancelOrder() throws CloneNotSupportedException, DomainValidationException {
        var carRepository = new CarInMemoryRepository();
        var detailRepository = new DetailInMemoryRepository();
        var carDealershipManagerRepository = new CarDealershipManagerInMemoryRepository();
        var carConfigurationRepository = new CarConfigurationInMemoryRepository();

        var configurationService = new ConfigurationService(carConfigurationRepository, carRepository, detailRepository);
        var detailService = new DetailService(detailRepository, carRepository);

        carDealershipManagerRepository.add(new CarDealershipManager());

        var interior = new Detail(DetailType.INTERTIOR, "Тканевый Graphite", 0);
        UUID interiorId = interior.getDetailId();
        detailRepository.add(interior);

        var transmission = new Detail(DetailType.TRANSMISSION, "Автоматическая 8AT", 0);
        UUID transmissionId = transmission.getDetailId();
        detailRepository.add(transmission);

        var rudder = new Detail(DetailType.RUDDER, "Спортивный кожаный (Standard)", 0);
        UUID rudderId = rudder.getDetailId();
        detailRepository.add(rudder);

        var wheels = new Detail(DetailType.WHEELS, "17’’ Standard", 0);
        UUID wheelsId = wheels.getDetailId();
        detailRepository.add(wheels);

        var interiorSecond = new Detail(DetailType.INTERTIOR, "Спортивный Perfomance", 110000);
        UUID interiorSecondId = interiorSecond.getDetailId();
        detailRepository.add(interiorSecond);

        detailService.AddCompetableModel(interiorId, "BMW", "320i");
        detailService.AddCompetableModel(transmissionId, "BMW", "320i");
        detailService.AddCompetableModel(rudderId, "BMW", "320i");
        detailService.AddCompetableModel(wheelsId, "BMW", "320i");

        detailService.AddCompetableModel(interiorSecondId, "BMW", "340i");
        
        var configuration = new Configuration(interiorId,rudderId,transmissionId,wheelsId);
        UUID baseConfigurationId = configuration.getConfigurationId();
        carConfigurationRepository.add(configuration);

        var carFirst = new Car(222222, "BMW", "320i", "седан", "бензин",
                222, 1.5, "механическая", "передний", "чёрный", baseConfigurationId);
        carRepository.add(carFirst);
        UUID carId = carFirst.getCarID();

        Configuration newConfiguration = configurationService.startConfiguration(carId);

        DomainValidationException exception = Assertions.assertThrows(DomainValidationException.class, () ->
            configurationService.addDetailToConfiguration(carId, newConfiguration.getConfigurationId(), interiorSecondId));
        Assertions.assertEquals("Выбранный интерьер не доступен для модели BMW 320i", exception.getMessage());
    }

        
}
