package ru.tkachenko.dto.configuration;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import ru.tkachenko.dto.details.DetailRequestDTO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

@Getter
@Builder
public class ConfigurationRequestDTO {
    private UUID id;
    private ArrayList<UUID> details;
}
