package ru.tkachenko.dto.details;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.*;

@Getter
public class DetailRequestDTO {
    private UUID id;
    private String variant;
    private BigDecimal price;
    private String discriminatorValue;
    private ArrayList<Map.Entry<String, String>> supportedModels;
}
