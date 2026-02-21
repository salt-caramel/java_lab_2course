package ru.tkachenko.businesslogic.services.carfilters.models;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;

import java.util.ArrayList;
import java.util.List;

public record FilterContext(CarSettings settingName, ArrayList<String> parameters, List<Car> cars, boolean hasBrand) {}
