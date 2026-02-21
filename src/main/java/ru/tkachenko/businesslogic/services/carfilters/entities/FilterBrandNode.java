package ru.tkachenko.businesslogic.services.carfilters.entities;

import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterNodeLinkBase;
import ru.tkachenko.businesslogic.services.carfilters.models.InvalidFilterArgumentException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;

import java.util.List;

public class FilterBrandNode extends FilterNodeLinkBase {

    @Override
    public List<Car> apply(FilterContext context) throws InvalidFilterArgumentException, DomainValidationException {
        if (context.settingName() != CarSettings.BRAND){
            return callNext(context);
        }
        if (context.parameters().size() != 1){
            throw new InvalidFilterArgumentException("brand can have just one filter argument");
        }
        String brand = context.parameters().get(0);
        return context.cars().stream().filter(x -> x.getBrand() == brand).toList();
    }
}
