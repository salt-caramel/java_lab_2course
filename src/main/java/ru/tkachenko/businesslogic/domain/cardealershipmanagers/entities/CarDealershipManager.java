package ru.tkachenko.businesslogic.domain.cardealershipmanagers.entities;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor
public class CarDealershipManager {
    private UUID id;
    private String name;
    public CarDealershipManager(String name){
        this.name = name;
    }
}
