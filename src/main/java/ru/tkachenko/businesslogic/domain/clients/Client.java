package ru.tkachenko.businesslogic.domain.clients;

import lombok.Getter;
import ru.tkachenko.businesslogic.services.carfilters.entities.*;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterNodeLink;
import ru.tkachenko.businesslogic.services.carfilters.models.InvalidFilterArgumentException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerRepository;
import ru.tkachenko.dataaccess.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockRepository;
import ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.requestforatestdriverepositories.RequestForATestDriveRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Client{

    @Getter
    private UUID clientId = UUID.randomUUID() ;
    public Client(){
        clientId = UUID.randomUUID();
    }

}
