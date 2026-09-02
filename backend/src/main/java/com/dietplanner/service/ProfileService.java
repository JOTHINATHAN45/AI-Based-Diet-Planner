package com.dietplanner.service;

import com.dietplanner.dto.ProfileRequest;
import com.dietplanner.dto.UserResponse;
import com.dietplanner.exception.ResourceNotFoundException;
import com.dietplanner.model.DietPlan;
import com.dietplanner.model.HealthProfile;
import com.dietplanner.model.MacroSplit;
import com.dietplanner.model.User;
import com.dietplanner.repository.DietPlanRepository;
import com.dietplanner.repository.UserRepository;
import com.dietplanner.util.DietRuleEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class ProfileService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DietPlanRepository dietPlanRepository;

    @Autowired
    private DietRuleEngine ruleEngine;

    public UserResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToUserResponse(user);
    }

    public UserResponse updateProfile(String email, ProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setName(request.getName());

        HealthProfile profile = HealthProfile.builder()
                .age(request.getAge())
                .gender(request.getGender())
                .height(request.getHeight())
                .weight(request.getWeight())
                .activityLevel(request.getActivityLevel())
                .foodPreference(request.getFoodPreference())
                .allergies(request.getAllergies() != null ? request.getAllergies() : new ArrayList<>())
                .fitnessGoal(request.getFitnessGoal())
                .build();

        user.setHealthProfile(profile);
        User savedUser = userRepository.save(user);

        // Auto-generate and save a DietPlan based on this updated profile
        double bmr = ruleEngine.calculateBMR(profile.getWeight(), profile.getHeight(), profile.getAge(), profile.getGender());
        double tdee = ruleEngine.calculateTDEE(bmr, profile.getActivityLevel());
        double targetCalories = ruleEngine.calculateTargetCalories(tdee, profile.getFitnessGoal(), profile.getGender());
        MacroSplit macroSplit = ruleEngine.getMacroSplit(profile.getFitnessGoal());

        DietPlan dietPlan = DietPlan.builder()
                .userId(savedUser.getId())
                .goal(profile.getFitnessGoal())
                .targetCalories(Math.round(targetCalories * 100.0) / 100.0)
                .macroSplit(macroSplit)
                .build();

        dietPlanRepository.save(dietPlan);

        return mapToUserResponse(savedUser);
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .healthProfile(user.getHealthProfile())
                .build();
    }
}
