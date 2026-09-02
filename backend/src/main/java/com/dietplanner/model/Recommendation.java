package com.dietplanner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "recommendations")
public class Recommendation {
    @Id
    private String id;
    
    private String userId;
    
    private Instant date; // Timestamp of recommendation
    
    private Double bmi;
    private Double bmr;
    private Double tdee;
    
    private DietPlan generatedPlan; // The corresponding plan targets
}
