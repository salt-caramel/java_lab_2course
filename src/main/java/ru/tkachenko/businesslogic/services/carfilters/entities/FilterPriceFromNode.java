package ru.tkachenko.businesslogic.services.carfilters.entities;

import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterNodeLinkBase;
import ru.tkachenko.businesslogic.services.carfilters.models.InvalidFilterArgumentException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;
import ru.tkachenko.businesslogic.domain.DomainValidationException;

import java.math.BigDecimal;
import java.util.List;

public class FilterPriceFromNode extends FilterNodeLinkBase {

    @Override
    public List<Car> apply(FilterContext context) throws InvalidFilterArgumentException, DomainValidationException {
        if (context.settingName() != CarSettings.PRICEFROM){
            return callNext(context);
        }
        if (context.parameters().size() != 1){
            throw new InvalidFilterArgumentException("price from can have just one filter argument");
        }

        double priceFrom;

        try {
            priceFrom = Double.parseDouble(context.parameters().getFirst());
        }catch(NumberFormatException ex){
            throw new DomainValidationException("неправильно введено число");
        }

        return context.cars().stream().filter(x -> x.getPrice().getValue().compareTo(new BigDecimal(priceFrom)) == -1).toList();
    }
}
