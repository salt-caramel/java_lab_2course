package ru.tkachenko.businesslogic.services.carfilters.entities;

import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterNodeLinkBase;
import ru.tkachenko.businesslogic.services.carfilters.models.InvalidFilterArgumentException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;

import java.util.ArrayList;
import java.util.List;

public class FilterModelNode extends FilterNodeLinkBase {

    @Override
    public List<Car> apply(FilterContext context) throws InvalidFilterArgumentException, DomainValidationException {
        if (context.settingName() != CarSettings.MODEL){
            return callNext(context);
        }

        if (!context.hasBrand()) throw new DomainValidationException("нельзя выбирать модель машины, пока не выбран бренд");

        ArrayList<String> models = context.parameters();
        return context.cars().stream().filter(x -> models.contains(x.getModel())).toList();
    }
}
