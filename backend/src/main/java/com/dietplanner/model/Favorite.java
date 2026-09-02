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
@Document(collection = "favorites")
@CompoundIndexes({
    @CompoundIndex(name = "user_favorite_food_idx", def = "{'userId': 1, 'foodItemId': 1}", unique = true)
})
public class Favorite {
    @Id
    private String id;
    
    private String userId;
    
    private String foodItemId;
    
    @Builder.Default
    private Instant savedAt = Instant.now();
}
