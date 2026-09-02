package com.dietplanner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MacroSplit {
    private Double protein; // percentage e.g., 35.0
    private Double carbs;   // percentage e.g., 35.0
    private Double fat;     // percentage e.g., 30.0
}
