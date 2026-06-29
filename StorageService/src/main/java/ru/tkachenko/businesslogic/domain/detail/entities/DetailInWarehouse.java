package ru.tkachenko.businesslogic.domain.detail.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.domain.Price;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class DetailInWarehouse{

    protected UUID id;
    protected String variant;
    protected Price price;
    protected HashMap<String, HashSet<String>> supportedModels;
    protected Integer remains;
    @Builder.Default
    protected Integer reserve = 0;

    public void addRemains(Integer quantity){
        remains = remains+quantity;
    }

    public boolean canReserve(){
        return remains > 0;
    }

    public void reserve(){
        if (!canReserve()) {
            throw new DomainValidationException("этой детали нет в наличии, поэтому невозомжно зарезервировать");
        }
        remains = remains-1;
        reserve = reserve+1;
    }

    public boolean canGetFromReserve() {
        return reserve != 0;
    }

    public void getFromReserve() {
        if (reserve != 0){
            reserve = reserve-1;
        }else {
            throw new DomainValidationException("деталь ранее не была зарезервирована");
        }

    }
}
