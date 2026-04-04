package ru.tkachenko.businesslogic.domain.cardealershipmanagers.entities;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class CarDealershipManager {
    private UUID id;
    private String name;
}
