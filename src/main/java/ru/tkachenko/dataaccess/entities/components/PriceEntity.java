package ru.tkachenko.dataaccess.entities.components;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor
@Getter
@Embeddable
@EqualsAndHashCode
public class PriceEntity{
    @Column(name="price")
    private BigDecimal value;

    public  PriceEntity(BigDecimal value){
        this.value = value;
    }
}