package com.dietplanner.service;

import com.dietplanner.exception.ResourceNotFoundException;
import com.dietplanner.model.*;
import com.dietplanner.repository.*;
import com.dietplanner.util.DietRuleEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DietService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodItemRepository foodItemRepository;

    @Autowired
    private DietPlanRepository dietPlanRepository;

    @Autowired
    private MealPlanRepository mealPlanRepository;

    @Autowired
    private RecommendationRepository recommendationRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private DietRuleEngine ruleEngine;

    public Recommendation generateRecommendation(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        HealthProfile profile = user.getHealthProfile();
        if (profile == null) {
            throw new IllegalArgumentException("Please complete your health profile first.");
        }

        double bmi = ruleEngine.calculateBMI(profile.getWeight(), profile.getHeight());
        double bmr = ruleEngine.calculateBMR(profile.getWeight(), profile.getHeight(), profile.getAge(), profile.getGender());
        double tdee = ruleEngine.calculateTDEE(bmr, profile.getActivityLevel());
        double targetCalories = ruleEngine.calculateTargetCalories(tdee, profile.getFitnessGoal(), profile.getGender());
        MacroSplit macroSplit = ruleEngine.getMacroSplit(profile.getFitnessGoal());

        DietPlan dietPlan = dietPlanRepository.findFirstByUserIdOrderByCreatedAtDesc(user.getId())
                .orElseGet(() -> {
                    DietPlan dp = DietPlan.builder()
                            .userId(user.getId())
                            .goal(profile.getFitnessGoal())
                            .targetCalories(Math.round(targetCalories * 100.0) / 100.0)
                            .macroSplit(macroSplit)
                            .build();
                    return dietPlanRepository.save(dp);
                });

        Recommendation recommendation = Recommendation.builder()
                .userId(user.getId())
                .date(Instant.now())
                .bmi(Math.round(bmi * 100.0) / 100.0)
                .bmr(Math.round(bmr * 100.0) / 100.0)
                .tdee(Math.round(tdee * 100.0) / 100.0)
                .generatedPlan(dietPlan)
                .build();

        return recommendationRepository.save(recommendation);
    }

    public List<Recommendation> getRecommendationsHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return recommendationRepository.findByUserIdOrderByDateDesc(user.getId());
    }

    public MealPlan getTodayMealPlan(String email, String date) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        HealthProfile profile = user.getHealthProfile();
        if (profile == null) {
            throw new IllegalArgumentException("Please complete your health profile first.");
        }

        Optional<MealPlan> existingPlan = mealPlanRepository.findByUserIdAndDate(user.getId(), date);
        if (existingPlan.isPresent()) {
            return existingPlan.get();
        }

        // Generate a new one
        DietPlan dietPlan = dietPlanRepository.findFirstByUserIdOrderByCreatedAtDesc(user.getId())
                .orElseGet(() -> {
                    double bmr = ruleEngine.calculateBMR(profile.getWeight(), profile.getHeight(), profile.getAge(), profile.getGender());
                    double tdee = ruleEngine.calculateTDEE(bmr, profile.getActivityLevel());
                    double targetCalories = ruleEngine.calculateTargetCalories(tdee, profile.getFitnessGoal(), profile.getGender());
                    MacroSplit macroSplit = ruleEngine.getMacroSplit(profile.getFitnessGoal());
                    DietPlan dp = DietPlan.builder()
                            .userId(user.getId())
                            .goal(profile.getFitnessGoal())
                            .targetCalories(Math.round(targetCalories * 100.0) / 100.0)
                            .macroSplit(macroSplit)
                            .build();
                    return dietPlanRepository.save(dp);
                });

        double totalCalories = dietPlan.getTargetCalories();
        List<FoodItem> allFoods = foodItemRepository.findAll();
        List<FoodItem> eligibleFoods = ruleEngine.filterFoods(allFoods, profile.getFoodPreference(), profile.getAllergies());

        List<FoodItem> breakfast = ruleEngine.selectMealsForSlot(eligibleFoods, totalCalories * 0.25, "Breakfast");
        List<FoodItem> lunch = ruleEngine.selectMealsForSlot(eligibleFoods, totalCalories * 0.35, "Lunch");
        List<FoodItem> dinner = ruleEngine.selectMealsForSlot(eligibleFoods, totalCalories * 0.30, "Dinner");
        List<FoodItem> snacks = ruleEngine.selectMealsForSlot(eligibleFoods, totalCalories * 0.10, "Snack");

        MealPlan mealPlan = MealPlan.builder()
                .userId(user.getId())
                .date(date)
                .breakfast(breakfast)
                .lunch(lunch)
                .dinner(dinner)
                .snacks(snacks)
                .build();

        return mealPlanRepository.save(mealPlan);
    }

    public MealPlan regenerateTodayMealPlan(String email, String date) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        mealPlanRepository.findByUserIdAndDate(user.getId(), date)
                .ifPresent(mealPlanRepository::delete);

        return getTodayMealPlan(email, date);
    }

    public MealPlan swapMealItem(String email, String date, String category, String foodIdToReplace) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        HealthProfile profile = user.getHealthProfile();
        if (profile == null) {
            throw new IllegalArgumentException("Please complete your health profile first.");
        }

        MealPlan mealPlan = mealPlanRepository.findByUserIdAndDate(user.getId(), date)
                .orElseThrow(() -> new ResourceNotFoundException("Meal plan not found for today. Generate one first."));

        List<FoodItem> listToModify = switch (category.toLowerCase()) {
            case "breakfast" -> mealPlan.getBreakfast();
            case "lunch" -> mealPlan.getLunch();
            case "dinner" -> mealPlan.getDinner();
            case "snacks", "snack" -> mealPlan.getSnacks();
            default -> throw new IllegalArgumentException("Invalid meal category");
        };

        FoodItem itemToReplace = listToModify.stream()
                .filter(f -> f.getId().equals(foodIdToReplace))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Food item to replace not found in this meal slot."));

        // Load replacement candidates
        List<FoodItem> allFoods = foodItemRepository.findAll();
        List<FoodItem> eligibleFoods = ruleEngine.filterFoods(allFoods, profile.getFoodPreference(), profile.getAllergies());
        
        List<FoodItem> categoryFoods = eligibleFoods.stream()
                .filter(f -> category.equalsIgnoreCase(f.getCategory()) && !f.getId().equals(foodIdToReplace))
                .collect(Collectors.toList());

        if (categoryFoods.isEmpty()) {
            throw new IllegalArgumentException("No other foods in category to swap with.");
        }

        // Pick one randomly
        Collections.shuffle(categoryFoods);
        FoodItem replacement = categoryFoods.get(0);

        int index = listToModify.indexOf(itemToReplace);
        listToModify.set(index, replacement);

        return mealPlanRepository.save(mealPlan);
    }

    public void addFavorite(String email, String foodItemId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        FoodItem food = foodItemRepository.findById(foodItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found"));

        if (favoriteRepository.existsByUserIdAndFoodItemId(user.getId(), foodItemId)) {
            return; // Already favorited
        }

        Favorite fav = Favorite.builder()
                .userId(user.getId())
                .foodItemId(foodItemId)
                .build();

        favoriteRepository.save(fav);
    }

    public void removeFavorite(String email, String foodItemId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        favoriteRepository.findByUserIdAndFoodItemId(user.getId(), foodItemId)
                .ifPresent(favoriteRepository::delete);
    }

    public List<FoodItem> getFavorites(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Favorite> favorites = favoriteRepository.findByUserId(user.getId());
        List<String> foodIds = favorites.stream().map(Favorite::getFoodItemId).collect(Collectors.toList());

        List<FoodItem> items = new ArrayList<>();
        foodItemRepository.findAllById(foodIds).forEach(items::add);
        return items;
    }
}
