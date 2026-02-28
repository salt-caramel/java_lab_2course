package ru.tkachenko.businesslogic.domain.cardealershipmanagers;

import lombok.Getter;

import java.util.UUID;

public class CarDealershipManager {

    @Getter
    private UUID managerId = UUID.randomUUID();
}
