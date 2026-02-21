package ru.tkachenko.businesslogic.services.carfilters.entities;

import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterNodeLinkBase;
import ru.tkachenko.businesslogic.services.carfilters.models.InvalidFilterArgumentException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;

import java.util.ArrayList;
import java.util.List;

public class FilterColoNode extends FilterNodeLinkBase {

    @Override
    public List<Car> apply(FilterContext context) throws InvalidFilterArgumentException, DomainValidationException {
        if (context.settingName() != CarSettings.COLOR){
            return callNext(context);
        }

        ArrayList<String> colors = context.parameters();
        return context.cars().stream().filter(x -> colors.contains(x.getColor())).toList();
    }
}
