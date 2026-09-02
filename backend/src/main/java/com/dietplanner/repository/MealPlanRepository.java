package com.dietplanner.repository;

import com.dietplanner.model.MealPlan;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MealPlanRepository extends MongoRepository<MealPlan, String> {
    Optional<MealPlan> findByUserIdAndDate(String userId, String date);
}
