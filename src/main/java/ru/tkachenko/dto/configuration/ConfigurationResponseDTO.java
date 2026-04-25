package ru.tkachenko.dto.configuration;

import lombok.*;

import java.util.ArrayList;
import java.util.UUID;

@Data
@NoArgsConstructor
public class ConfigurationResponseDTO {
    private UUID id;
    private ArrayList<UUID> details;
}
