package com.dietplanner.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileRequest {
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotNull(message = "Age is required")
    @Min(value = 10, message = "Age must be at least 10")
    @Max(value = 100, message = "Age cannot exceed 100")
    private Integer age;
    
    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "^(Male|Female)$", message = "Gender must be 'Male' or 'Female'")
    private String gender;
    
    @NotNull(message = "Height is required")
    @Min(value = 50, message = "Height must be at least 50 cm")
    @Max(value = 250, message = "Height cannot exceed 250 cm")
    private Double height;
    
    @NotNull(message = "Weight is required")
    @Min(value = 20, message = "Weight must be at least 20 kg")
    @Max(value = 300, message = "Weight cannot exceed 300 kg")
    private Double weight;
    
    @NotBlank(message = "Activity level is required")
    @Pattern(
        regexp = "^(Sedentary|Lightly active|Moderately active|Very active|Extra active)$",
        message = "Invalid activity level"
    )
    private String activityLevel;
    
    @NotBlank(message = "Food preference is required")
    @Pattern(regexp = "^(Veg|Non-Veg|Vegan)$", message = "Food preference must be 'Veg', 'Non-Veg', or 'Vegan'")
    private String foodPreference;
    
    private List<String> allergies;
    
    @NotBlank(message = "Fitness goal is required")
    @Pattern(
        regexp = "^(Weight Loss|Weight Gain|Maintain Weight)$",
        message = "Fitness goal must be 'Weight Loss', 'Weight Gain', or 'Maintain Weight'"
    )
    private String fitnessGoal;
}
