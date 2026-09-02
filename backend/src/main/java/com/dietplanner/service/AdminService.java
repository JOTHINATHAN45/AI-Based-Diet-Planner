package com.dietplanner.service;

import com.dietplanner.exception.ResourceNotFoundException;
import com.dietplanner.model.User;
import com.dietplanner.repository.FoodItemRepository;
import com.dietplanner.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodItemRepository foodItemRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    public Page<User> getUsers(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        Query query = new Query().with(pageable);
        if (name != null && !name.trim().isEmpty()) {
            query.addCriteria(Criteria.where("name").regex(name.trim(), "i"));
        }
        
        long count = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), User.class);
        List<User> users = mongoTemplate.find(query, User.class);
        
        // Hide password hashes for safety
        users.forEach(u -> u.setPasswordHash(null));
        
        return new PageImpl<>(users, pageable, count);
    }

    public User getUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        user.setPasswordHash(null);
        return user;
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalUsers = userRepository.count();
        long totalFoods = foodItemRepository.count();

        stats.put("totalUsers", totalUsers);
        stats.put("totalFoods", totalFoods);

        // Aggregate Goals
        Aggregation goalAgg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("healthProfile").exists(true)),
                Aggregation.group("healthProfile.fitnessGoal").count().as("count"),
                Aggregation.project("count").and("_id").as("goal")
        );
        AggregationResults<Map> goalResults = mongoTemplate.aggregate(goalAgg, User.class, Map.class);
        Map<String, Long> goalCounts = new HashMap<>();
        for (Map result : goalResults.getMappedResults()) {
            String goal = result.get("goal") != null ? result.get("goal").toString() : "Not Specified";
            Long count = Long.parseLong(result.get("count").toString());
            goalCounts.put(goal, count);
        }
        stats.put("mostCommonGoals", goalCounts);

        // Aggregate Preferences
        Aggregation prefAgg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("healthProfile").exists(true)),
                Aggregation.group("healthProfile.foodPreference").count().as("count"),
                Aggregation.project("count").and("_id").as("preference")
        );
        AggregationResults<Map> prefResults = mongoTemplate.aggregate(prefAgg, User.class, Map.class);
        Map<String, Long> prefCounts = new HashMap<>();
        for (Map result : prefResults.getMappedResults()) {
            String pref = result.get("preference") != null ? result.get("preference").toString() : "Not Specified";
            Long count = Long.parseLong(result.get("count").toString());
            prefCounts.put(pref, count);
        }
        stats.put("foodPreferences", prefCounts);

        return stats;
    }
}
