package ru.tkachenko.dto.configuration;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.UUID;

@Getter
public class ConfigurationResponseDTO {
    private UUID id;
    @Setter
    private ArrayList<UUID> details;
}
