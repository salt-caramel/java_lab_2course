package ru.tkachenko.businesslogic.services.carfilters.entities;

import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterNodeLinkBase;
import ru.tkachenko.businesslogic.services.carfilters.models.InvalidFilterArgumentException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;
import ru.tkachenko.businesslogic.domain.DomainValidationException;

import java.math.BigDecimal;
import java.util.List;

public class FilterPriceUpToNode extends FilterNodeLinkBase {
    @Override
    public List<Car> apply(FilterContext context) throws InvalidFilterArgumentException, DomainValidationException {
        if (context.settingName() != CarSettings.PRICEUPTO){
            return callNext(context);
        }
        double priceUpTo;

        try {
            priceUpTo = Double.parseDouble(context.parameters().getFirst());
        }catch(NumberFormatException ex){
            throw new DomainValidationException("неправильно введено число");
        }

        return context.cars().stream().filter(x -> x.getPrice().getValue().compareTo(new BigDecimal(priceUpTo)) == 1).toList();
    }
}
