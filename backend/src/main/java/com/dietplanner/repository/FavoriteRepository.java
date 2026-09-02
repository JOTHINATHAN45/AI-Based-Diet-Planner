package com.dietplanner.repository;

import com.dietplanner.model.Favorite;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends MongoRepository<Favorite, String> {
    List<Favorite> findByUserId(String userId);
    boolean existsByUserIdAndFoodItemId(String userId, String foodItemId);
    Optional<Favorite> findByUserIdAndFoodItemId(String userId, String foodItemId);
}
