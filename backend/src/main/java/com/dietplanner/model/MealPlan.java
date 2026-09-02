package com.dietplanner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "mealPlans")
@CompoundIndexes({
    @CompoundIndex(name = "user_date_idx", def = "{'userId': 1, 'date': 1}", unique = true)
})
public class MealPlan {
    @Id
    private String id;
    
    private String userId;
    
    private String date; // "YYYY-MM-DD"
    
    private List<FoodItem> breakfast;
    private List<FoodItem> lunch;
    private List<FoodItem> dinner;
    private List<FoodItem> snacks;
}
