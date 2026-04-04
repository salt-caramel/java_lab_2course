package ru.tkachenko.businesslogic.domain.cars.models;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Getter
@NoArgsConstructor
public class Price{

    private BigDecimal value;

    public Price(BigDecimal value){
        this.value = value;
    }

    public Price add(Price anotherPrice){
        return new Price(this.value.add(anotherPrice.getValue()));
    }

    public boolean isPositiveOrZero(){
        if(value.compareTo(BigDecimal.valueOf(0)) == -1){
            return false;
        }
        return true;
    }

}
