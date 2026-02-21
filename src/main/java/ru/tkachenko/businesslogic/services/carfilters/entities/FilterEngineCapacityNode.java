package ru.tkachenko.businesslogic.services.carfilters.entities;

import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterNodeLinkBase;
import ru.tkachenko.businesslogic.services.carfilters.models.InvalidFilterArgumentException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;

import java.util.List;

public class FilterEngineCapacityNode extends FilterNodeLinkBase {

    @Override
    public List<Car> apply(FilterContext context) throws InvalidFilterArgumentException, DomainValidationException {
        if (context.settingName() != CarSettings.ENGINECAPACITY){
            return callNext(context);
        }

        List<Double> engineCapacity;

        try {
            engineCapacity = context.parameters().stream().map(x -> Double.parseDouble(x)).toList();
        }catch(NumberFormatException ex){
            throw new DomainValidationException("неправильно введено число");
        }

        return context.cars().stream().filter(x -> engineCapacity.contains(x.getEngineCapacity())).toList();
    }
}
