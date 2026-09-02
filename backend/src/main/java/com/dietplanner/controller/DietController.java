package com.dietplanner.controller;

import com.dietplanner.dto.StandardResponse;
import com.dietplanner.model.FoodItem;
import com.dietplanner.model.MealPlan;
import com.dietplanner.model.Recommendation;
import com.dietplanner.service.DietService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class DietController {

    @Autowired
    private DietService dietService;

    // Recommendations
    @PostMapping("/recommendations")
    public ResponseEntity<StandardResponse<Recommendation>> generateRecommendation(
            @AuthenticationPrincipal UserDetails userDetails) {
        Recommendation rec = dietService.generateRecommendation(userDetails.getUsername());
        return ResponseEntity.ok(StandardResponse.success(rec, "Recommendation generated successfully"));
    }

    @GetMapping("/recommendations")
    public ResponseEntity<StandardResponse<List<Recommendation>>> getRecommendationsHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<Recommendation> history = dietService.getRecommendationsHistory(userDetails.getUsername());
        return ResponseEntity.ok(StandardResponse.success(history, "Recommendations history retrieved"));
    }

    // Meal Plans
    @GetMapping("/meal-plans/today")
    public ResponseEntity<StandardResponse<MealPlan>> getTodayMealPlan(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String date) {
        MealPlan mealPlan = dietService.getTodayMealPlan(userDetails.getUsername(), date);
        return ResponseEntity.ok(StandardResponse.success(mealPlan, "Today's meal plan retrieved"));
    }

    @PostMapping("/meal-plans/regenerate")
    public ResponseEntity<StandardResponse<MealPlan>> regenerateTodayMealPlan(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String date) {
        MealPlan mealPlan = dietService.regenerateTodayMealPlan(userDetails.getUsername(), date);
        return ResponseEntity.ok(StandardResponse.success(mealPlan, "Meal plan regenerated successfully"));
    }

    @PostMapping("/meal-plans/swap")
    public ResponseEntity<StandardResponse<MealPlan>> swapMealItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        String date = request.get("date");
        String category = request.get("category");
        String foodId = request.get("foodId");
        
        if (date == null || category == null || foodId == null) {
            throw new IllegalArgumentException("Fields 'date', 'category', and 'foodId' are required.");
        }

        MealPlan mealPlan = dietService.swapMealItem(userDetails.getUsername(), date, category, foodId);
        return ResponseEntity.ok(StandardResponse.success(mealPlan, "Food item swapped successfully"));
    }

    // Favorites
    @GetMapping("/meal-plans/favorites")
    public ResponseEntity<StandardResponse<List<FoodItem>>> getFavorites(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<FoodItem> favs = dietService.getFavorites(userDetails.getUsername());
        return ResponseEntity.ok(StandardResponse.success(favs, "Favorite foods retrieved"));
    }

    @PostMapping("/meal-plans/favorites")
    public ResponseEntity<StandardResponse<Void>> addFavorite(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        String foodItemId = request.get("foodItemId");
        if (foodItemId == null) {
            throw new IllegalArgumentException("Field 'foodItemId' is required");
        }
        dietService.addFavorite(userDetails.getUsername(), foodItemId);
        return ResponseEntity.ok(StandardResponse.success(null, "Food item saved to favorites"));
    }

    @DeleteMapping("/meal-plans/favorites/{foodId}")
    public ResponseEntity<StandardResponse<Void>> removeFavorite(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String foodId) {
        dietService.removeFavorite(userDetails.getUsername(), foodId);
        return ResponseEntity.ok(StandardResponse.success(null, "Food item removed from favorites"));
    }
}
