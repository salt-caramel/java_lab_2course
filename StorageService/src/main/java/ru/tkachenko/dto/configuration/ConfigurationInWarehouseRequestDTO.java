package ru.tkachenko.dto.configuration;

import lombok.Builder;
import lombok.Getter;

import java.util.ArrayList;
import java.util.UUID;

@Getter
@Builder
public class ConfigurationInWarehouseRequestDTO {
    private UUID id;
    private ArrayList<UUID> details;
}
