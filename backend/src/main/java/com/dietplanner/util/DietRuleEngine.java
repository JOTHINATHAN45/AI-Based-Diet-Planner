package com.dietplanner.util;

import com.dietplanner.model.DietPlan;
import com.dietplanner.model.FoodItem;
import com.dietplanner.model.MacroSplit;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DietRuleEngine {

    public double calculateBMI(double weightKg, double heightCm) {
        double heightM = heightCm / 100.0;
        return weightKg / (heightM * heightM);
    }

    public String getBMICategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25.0) return "Normal";
        if (bmi < 30.0) return "Overweight";
        return "Obese";
    }

    public double calculateBMR(double weightKg, double heightCm, int ageYears, String gender) {
        if ("Male".equalsIgnoreCase(gender)) {
            return 10.0 * weightKg + 6.25 * heightCm - 5.0 * ageYears + 5.0;
        } else {
            return 10.0 * weightKg + 6.25 * heightCm - 5.0 * ageYears - 161.0;
        }
    }

    public double calculateTDEE(double bmr, String activityLevel) {
        double multiplier = switch (activityLevel) {
            case "Sedentary" -> 1.2;
            case "Lightly active" -> 1.375;
            case "Moderately active" -> 1.55;
            case "Very active" -> 1.725;
            case "Extra active" -> 1.9;
            default -> 1.2;
        };
        return bmr * multiplier;
    }

    public double calculateTargetCalories(double tdee, String goal, String gender) {
        double target = switch (goal) {
            case "Weight Loss" -> tdee - 500.0;
            case "Weight Gain" -> tdee + 500.0;
            default -> tdee; // "Maintain Weight"
        };

        // Floor limits
        double floor = "Male".equalsIgnoreCase(gender) ? 1500.0 : 1200.0;
        return Math.max(target, floor);
    }

    public MacroSplit getMacroSplit(String goal) {
        return switch (goal) {
            case "Weight Loss" -> MacroSplit.builder().protein(35.0).carbs(35.0).fat(30.0).build();
            case "Weight Gain" -> MacroSplit.builder().protein(25.0).carbs(50.0).fat(25.0).build();
            default -> MacroSplit.builder().protein(30.0).carbs(40.0).fat(30.0).build(); // Maintain Weight
        };
    }

    public List<FoodItem> filterFoods(List<FoodItem> allFoods, String preference, List<String> allergies) {
        return allFoods.stream()
                .filter(food -> {
                    // Preference check
                    if ("Vegan".equalsIgnoreCase(preference)) {
                        return "Vegan".equalsIgnoreCase(food.getDietType());
                    } else if ("Veg".equalsIgnoreCase(preference)) {
                        return "Veg".equalsIgnoreCase(food.getDietType()) || "Vegan".equalsIgnoreCase(food.getDietType());
                    } else {
                        // "Non-Veg" can eat anything
                        return true;
                    }
                })
                .filter(food -> {
                    // Allergen check (case-insensitive match)
                    if (allergies == null || allergies.isEmpty()) {
                        return true;
                    }
                    if (food.getAllergenTags() == null || food.getAllergenTags().isEmpty()) {
                        return true;
                    }
                    for (String allergy : allergies) {
                        for (String allergen : food.getAllergenTags()) {
                            if (allergen.trim().equalsIgnoreCase(allergy.trim())) {
                                return false; // Exclude
                            }
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    public List<FoodItem> selectMealsForSlot(List<FoodItem> eligibleFoods, double targetCalories, String category) {
        // Filter by category
        List<FoodItem> categoryFoods = eligibleFoods.stream()
                .filter(f -> category.equalsIgnoreCase(f.getCategory()))
                .collect(Collectors.toList());

        if (categoryFoods.isEmpty()) {
            return new ArrayList<>();
        }

        // Shuffle categoryFoods to introduce randomness/variety for recommendations
        List<FoodItem> shuffled = new ArrayList<>(categoryFoods);
        Collections.shuffle(shuffled);

        List<FoodItem> selected = new ArrayList<>();
        double currentCalories = 0;
        double lowerLimit = targetCalories * 0.9;
        double upperLimit = targetCalories * 1.1;

        for (FoodItem food : shuffled) {
            if (currentCalories + food.getCalories() <= upperLimit) {
                selected.add(food);
                currentCalories += food.getCalories();
                
                if (currentCalories >= lowerLimit) {
                    break; // Successfully matched target within ±10%
                }
            }
        }

        // Fallback: If we didn't reach the lowerLimit, and we have items, just return what we gathered.
        // If we gathered nothing because every item exceeds upperLimit, pick the single item closest to the target.
        if (selected.isEmpty()) {
            FoodItem closest = categoryFoods.get(0);
            double minDiff = Math.abs(closest.getCalories() - targetCalories);
            for (FoodItem food : categoryFoods) {
                double diff = Math.abs(food.getCalories() - targetCalories);
                if (diff < minDiff) {
                    closest = food;
                    minDiff = diff;
                }
            }
            selected.add(closest);
        }

        return selected;
    }
}
