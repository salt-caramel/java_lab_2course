package ru.tkachenko.dto.cardealershipmanager;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class CarDealershipManagerRequestDTO {
    private UUID id;
    private String name;
}
