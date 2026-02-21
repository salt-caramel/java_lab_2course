package ru.tkachenko.businesslogic.services.carfilters.models;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;

import java.util.List;

public abstract class FilterNodeLinkBase implements FilterNodeLink {

    private FilterNodeLink next;

    @Override
    public FilterNodeLink addNext(FilterNodeLink link) {
        if (next == null){
            next = link;
        }else{
            next.addNext(link);
        }
        return this;
    }

    protected List<Car> callNext(FilterContext context) throws InvalidFilterArgumentException, DomainValidationException {
        if (next == null){
            throw new InvalidFilterArgumentException();
        }

        return next.apply(context);
    }


}
