package com.dietplanner.repository;

import com.dietplanner.model.WaterTracker;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WaterTrackerRepository extends MongoRepository<WaterTracker, String> {
    Optional<WaterTracker> findByUserIdAndDate(String userId, String date);
    List<WaterTracker> findByUserIdOrderByDateAsc(String userId);
}
