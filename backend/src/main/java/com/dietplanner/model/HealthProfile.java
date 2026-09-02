package com.dietplanner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthProfile {
    private Integer age;
    private String gender; // "Male", "Female"
    private Double height; // in cm
    private Double weight; // in kg
    private String activityLevel; // "Sedentary", "Lightly active", "Moderately active", "Very active", "Extra active"
    private String foodPreference; // "Veg", "Non-Veg", "Vegan"
    private List<String> allergies;
    private String fitnessGoal; // "Weight Loss", "Weight Gain", "Maintain Weight"
}
