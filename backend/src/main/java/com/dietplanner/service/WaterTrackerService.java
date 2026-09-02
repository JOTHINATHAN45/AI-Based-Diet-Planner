package com.dietplanner.service;

import com.dietplanner.exception.ResourceNotFoundException;
import com.dietplanner.model.User;
import com.dietplanner.model.WaterTracker;
import com.dietplanner.repository.UserRepository;
import com.dietplanner.repository.WaterTrackerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WaterTrackerService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WaterTrackerRepository waterTrackerRepository;

    public WaterTracker logWater(String email, int consumedMl, String date, Integer targetMl) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Optional<WaterTracker> existingTracker = waterTrackerRepository.findByUserIdAndDate(user.getId(), date);
        WaterTracker tracker;

        if (existingTracker.isPresent()) {
            tracker = existingTracker.get();
            tracker.setConsumedMl(consumedMl);
            if (targetMl != null) {
                tracker.setTargetMl(targetMl);
            }
        } else {
            tracker = WaterTracker.builder()
                    .userId(user.getId())
                    .date(date)
                    .consumedMl(consumedMl)
                    .targetMl(targetMl != null ? targetMl : 2000)
                    .build();
        }

        return waterTrackerRepository.save(tracker);
    }

    public WaterTracker getTodayWater(String email, String date) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return waterTrackerRepository.findByUserIdAndDate(user.getId(), date)
                .orElseGet(() -> WaterTracker.builder()
                        .userId(user.getId())
                        .date(date)
                        .consumedMl(0)
                        .targetMl(2000)
                        .build());
    }

    public List<WaterTracker> getWaterHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return waterTrackerRepository.findByUserIdOrderByDateAsc(user.getId());
    }
}
