package com.dietplanner.service;

import com.dietplanner.exception.ResourceNotFoundException;
import com.dietplanner.model.FoodItem;
import com.dietplanner.repository.FoodItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class FoodService {

    @Autowired
    private FoodItemRepository foodItemRepository;

    public Page<FoodItem> searchFoods(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (name != null && !name.trim().isEmpty()) {
            return foodItemRepository.findByNameContainingIgnoreCase(name.trim(), pageable);
        }
        return foodItemRepository.findAll(pageable);
    }

    public FoodItem getFoodById(String id) {
        return foodItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found with ID: " + id));
    }

    public FoodItem createFood(FoodItem foodItem) {
        // Clear ID if passed to force creation
        foodItem.setId(null);
        return foodItemRepository.save(foodItem);
    }

    public FoodItem updateFood(String id, FoodItem foodItemDetails) {
        FoodItem foodItem = foodItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found with ID: " + id));

        foodItem.setName(foodItemDetails.getName());
        foodItem.setCalories(foodItemDetails.getCalories());
        foodItem.setProtein(foodItemDetails.getProtein());
        foodItem.setCarbs(foodItemDetails.getCarbs());
        foodItem.setFat(foodItemDetails.getFat());
        foodItem.setCategory(foodItemDetails.getCategory());
        foodItem.setDietType(foodItemDetails.getDietType());
        foodItem.setAllergenTags(foodItemDetails.getAllergenTags());

        return foodItemRepository.save(foodItem);
    }

    public void deleteFood(String id) {
        FoodItem foodItem = foodItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found with ID: " + id));
        foodItemRepository.delete(foodItem);
    }
}
