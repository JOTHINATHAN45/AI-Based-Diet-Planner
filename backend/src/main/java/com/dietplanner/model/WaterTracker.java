package com.dietplanner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "waterTracker")
@CompoundIndexes({
    @CompoundIndex(name = "user_water_date_idx", def = "{'userId': 1, 'date': 1}", unique = true)
})
public class WaterTracker {
    @Id
    private String id;
    
    private String userId;
    
    private String date; // "YYYY-MM-DD"
    
    @Builder.Default
    private Integer targetMl = 2000;
    
    private Integer consumedMl;
}
