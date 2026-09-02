package com.dietplanner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "foodItems")
public class FoodItem {
    @Id
    private String id;
    
    private String name;
    
    private Double calories; // kcal
    private Double protein;  // grams
    private Double carbs;    // grams
    private Double fat;      // grams
    
    private String category; // "Breakfast", "Lunch", "Dinner", "Snack"
    
    private String dietType; // "Veg", "Non-Veg", "Vegan"
    
    private List<String> allergenTags;
}
