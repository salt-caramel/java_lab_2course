package ru.tkachenko.businesslogic.services.carfilters.entities;

import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterNodeLinkBase;
import ru.tkachenko.businesslogic.services.carfilters.models.InvalidFilterArgumentException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;

import java.util.List;

public class FilterEnginePowerNode extends FilterNodeLinkBase {

    @Override
    public List<Car> apply(FilterContext context) throws InvalidFilterArgumentException, DomainValidationException {
        if (context.settingName() != CarSettings.ENGINEPOWER){
            return callNext(context);
        }

        List<Double> enginePower;

        try {
            enginePower = context.parameters().stream().map(x -> Double.parseDouble(x)).toList();
        }catch(NumberFormatException ex){
            throw new DomainValidationException("неправильно введено число");
        }

        return context.cars().stream().filter(x -> enginePower.contains(x.getEnginePower())).toList();
    }
}
