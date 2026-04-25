package ru.tkachenko.dto.details;

import lombok.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;


@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetailResponseDTO {
    private UUID id;
    private String variant;
    private BigDecimal price;
    private String discriminatorValue;
    private HashMap<String, HashSet<String>> supportedModels;
}
