package com.dietplanner.repository;

import com.dietplanner.model.DietPlan;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DietPlanRepository extends MongoRepository<DietPlan, String> {
    List<DietPlan> findByUserId(String userId);
    Optional<DietPlan> findFirstByUserIdOrderByCreatedAtDesc(String userId);
}
