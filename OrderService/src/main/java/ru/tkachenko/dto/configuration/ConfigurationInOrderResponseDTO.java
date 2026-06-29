package ru.tkachenko.dto.configuration;

import lombok.*;

import java.util.ArrayList;
import java.util.UUID;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class ConfigurationInOrderResponseDTO {
    private UUID id;
    private Boolean isDefault;
    private ArrayList<UUID> details;
}
