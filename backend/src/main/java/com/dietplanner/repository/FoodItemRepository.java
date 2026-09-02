package com.dietplanner.repository;

import com.dietplanner.model.FoodItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodItemRepository extends MongoRepository<FoodItem, String> {
    Page<FoodItem> findByNameContainingIgnoreCase(String name, Pageable pageable);
    List<FoodItem> findByCategory(String category);
    List<FoodItem> findByDietType(String dietType);
    List<FoodItem> findByCategoryAndDietType(String category, String dietType);
}
