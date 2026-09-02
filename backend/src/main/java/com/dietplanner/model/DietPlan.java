package com.dietplanner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "dietPlans")
public class DietPlan {
    @Id
    private String id;
    
    @Indexed
    private String userId;
    
    private String goal;
    
    private Double targetCalories;
    
    private MacroSplit macroSplit;
    
    @Builder.Default
    private Instant createdAt = Instant.now();
}
