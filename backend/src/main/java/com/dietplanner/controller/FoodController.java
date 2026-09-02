package com.dietplanner.controller;

import com.dietplanner.dto.StandardResponse;
import com.dietplanner.model.FoodItem;
import com.dietplanner.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/foods")
public class FoodController {

    @Autowired
    private FoodService foodService;

    @GetMapping
    public ResponseEntity<StandardResponse<Page<FoodItem>>> searchFoods(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<FoodItem> result = foodService.searchFoods(name, page, size);
        return ResponseEntity.ok(StandardResponse.success(result, "Foods fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StandardResponse<FoodItem>> getFoodById(@PathVariable String id) {
        FoodItem food = foodService.getFoodById(id);
        return ResponseEntity.ok(StandardResponse.success(food, "Food item retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StandardResponse<FoodItem>> createFood(@RequestBody FoodItem foodItem) {
        FoodItem food = foodService.createFood(foodItem);
        return ResponseEntity.ok(StandardResponse.success(food, "Food item created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StandardResponse<FoodItem>> updateFood(
            @PathVariable String id, 
            @RequestBody FoodItem foodItem) {
        FoodItem food = foodService.updateFood(id, foodItem);
        return ResponseEntity.ok(StandardResponse.success(food, "Food item updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StandardResponse<Void>> deleteFood(@PathVariable String id) {
        foodService.deleteFood(id);
        return ResponseEntity.ok(StandardResponse.success(null, "Food item deleted successfully"));
    }
}
