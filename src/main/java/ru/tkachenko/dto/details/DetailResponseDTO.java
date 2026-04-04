package ru.tkachenko.dto.details;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

@Getter
public class DetailResponseDTO {
    private UUID id;
    private String variant;
    @Setter
    private BigDecimal price;
    @Setter
    private String discriminatorValue;
    private HashMap<String, HashSet<String>> supportedModels;
}
