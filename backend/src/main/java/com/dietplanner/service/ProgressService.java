package com.dietplanner.service;

import com.dietplanner.exception.ResourceNotFoundException;
import com.dietplanner.model.HealthProfile;
import com.dietplanner.model.Progress;
import com.dietplanner.model.User;
import com.dietplanner.repository.ProgressRepository;
import com.dietplanner.repository.UserRepository;
import com.dietplanner.util.DietRuleEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class ProgressService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProgressRepository progressRepository;

    @Autowired
    private DietRuleEngine ruleEngine;

    public Progress logProgress(String email, double weight, double caloriesConsumed, String date) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        HealthProfile profile = user.getHealthProfile();
        double height = profile != null ? profile.getHeight() : 170.0; // Fallback default height
        double bmi = ruleEngine.calculateBMI(weight, height);
        bmi = Math.round(bmi * 100.0) / 100.0;

        Optional<Progress> existingProgress = progressRepository.findByUserIdAndDate(user.getId(), date);
        Progress progress;

        if (existingProgress.isPresent()) {
            progress = existingProgress.get();
            progress.setWeight(weight);
            progress.setBmi(bmi);
            progress.setCaloriesConsumed(caloriesConsumed);
            progress.setTimestamp(Instant.now());
        } else {
            progress = Progress.builder()
                    .userId(user.getId())
                    .date(date)
                    .weight(weight)
                    .bmi(bmi)
                    .caloriesConsumed(caloriesConsumed)
                    .build();
        }

        // Also update weight in user's profile if it was logged for today/latest
        if (profile != null) {
            profile.setWeight(weight);
            userRepository.save(user);
        }

        return progressRepository.save(progress);
    }

    public List<Progress> getProgressHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return progressRepository.findByUserIdOrderByDateAsc(user.getId());
    }
}
