package ru.tkachenko.businesslogic.domain.cars.models;

import lombok.Getter;

import java.math.BigDecimal;

public class Price implements Cloneable{
    @Getter
    private BigDecimal value;

    public Price(BigDecimal value){
        this.value = value;
    }

    public Price add(Price anotherPrice){
        return new Price(this.value.add(value));
    }

    public boolean isPositiveOrZero(){
        if(value.compareTo(BigDecimal.valueOf(0)) == -1){
            return false;
        }
        return true;
    }

    public Price clone(){
        return new Price(value);
    }
}
