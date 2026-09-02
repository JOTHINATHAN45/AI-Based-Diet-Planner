package com.dietplanner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "progress")
@CompoundIndexes({
    @CompoundIndex(name = "user_progress_date_idx", def = "{'userId': 1, 'date': 1}", unique = true)
})
public class Progress {
    @Id
    private String id;
    
    private String userId;
    
    private String date; // "YYYY-MM-DD"
    
    private Double weight;
    private Double bmi;
    private Double caloriesConsumed;
    
    @Builder.Default
    private Instant timestamp = Instant.now();
}
