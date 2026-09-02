package com.dietplanner.controller;

import com.dietplanner.dto.StandardResponse;
import com.dietplanner.model.MacroSplit;
import com.dietplanner.util.DietRuleEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/calculators")
public class CalculatorsController {

    @Autowired
    private DietRuleEngine ruleEngine;

    @GetMapping("/bmi")
    public ResponseEntity<StandardResponse<Map<String, Object>>> calculateBMI(
            @RequestParam double weight,
            @RequestParam double height) {
        
        if (weight <= 0 || height <= 0) {
            throw new IllegalArgumentException("Weight and height must be positive values");
        }

        double bmi = ruleEngine.calculateBMI(weight, height);
        String category = ruleEngine.getBMICategory(bmi);

        Map<String, Object> result = new HashMap<>();
        result.put("bmi", Math.round(bmi * 100.0) / 100.0);
        result.put("category", category);

        return ResponseEntity.ok(StandardResponse.success(result, "BMI calculated successfully"));
    }

    @GetMapping("/bmr")
    public ResponseEntity<StandardResponse<Map<String, Object>>> calculateBMR(
            @RequestParam double weight,
            @RequestParam double height,
            @RequestParam int age,
            @RequestParam String gender) {

        if (weight <= 0 || height <= 0 || age <= 0) {
            throw new IllegalArgumentException("Weight, height, and age must be positive values");
        }
        if (!"Male".equalsIgnoreCase(gender) && !"Female".equalsIgnoreCase(gender)) {
            throw new IllegalArgumentException("Gender must be 'Male' or 'Female'");
        }

        double bmr = ruleEngine.calculateBMR(weight, height, age, gender);

        Map<String, Object> result = new HashMap<>();
        result.put("bmr", Math.round(bmr * 100.0) / 100.0);

        return ResponseEntity.ok(StandardResponse.success(result, "BMR calculated successfully"));
    }

    @GetMapping("/calories")
    public ResponseEntity<StandardResponse<Map<String, Object>>> calculateCalories(
            @RequestParam double weight,
            @RequestParam double height,
            @RequestParam int age,
            @RequestParam String gender,
            @RequestParam String activityLevel,
            @RequestParam String fitnessGoal) {

        if (weight <= 0 || height <= 0 || age <= 0) {
            throw new IllegalArgumentException("Weight, height, and age must be positive values");
        }
        if (!"Male".equalsIgnoreCase(gender) && !"Female".equalsIgnoreCase(gender)) {
            throw new IllegalArgumentException("Gender must be 'Male' or 'Female'");
        }

        double bmr = ruleEngine.calculateBMR(weight, height, age, gender);
        double tdee = ruleEngine.calculateTDEE(bmr, activityLevel);
        double targetCalories = ruleEngine.calculateTargetCalories(tdee, fitnessGoal, gender);
        MacroSplit split = ruleEngine.getMacroSplit(fitnessGoal);

        Map<String, Object> result = new HashMap<>();
        result.put("bmr", Math.round(bmr * 100.0) / 100.0);
        result.put("tdee", Math.round(tdee * 100.0) / 100.0);
        result.put("targetCalories", Math.round(targetCalories * 100.0) / 100.0);
        result.put("macroSplit", split);

        // Grams conversion helper
        double pGrams = (targetCalories * (split.getProtein() / 100.0)) / 4.0;
        double cGrams = (targetCalories * (split.getCarbs() / 100.0)) / 4.0;
        double fGrams = (targetCalories * (split.getFat() / 100.0)) / 9.0;

        result.put("proteinGrams", Math.round(pGrams * 10.0) / 10.0);
        result.put("carbsGrams", Math.round(cGrams * 10.0) / 10.0);
        result.put("fatGrams", Math.round(fGrams * 10.0) / 10.0);

        return ResponseEntity.ok(StandardResponse.success(result, "Calorie goals calculated successfully"));
    }
}
