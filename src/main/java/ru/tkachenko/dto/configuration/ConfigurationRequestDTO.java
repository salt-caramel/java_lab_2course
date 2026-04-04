package ru.tkachenko.dto.configuration;

import lombok.Data;
import lombok.Getter;
import ru.tkachenko.dto.details.DetailRequestDTO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

@Getter
public class ConfigurationRequestDTO {
    private UUID id;
    private ArrayList<UUID> details;
}
