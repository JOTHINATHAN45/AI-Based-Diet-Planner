package com.dietplanner.controller;

import com.dietplanner.dto.StandardResponse;
import com.dietplanner.model.WaterTracker;
import com.dietplanner.service.WaterTrackerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/water-tracker")
public class WaterTrackerController {

    @Autowired
    private WaterTrackerService waterTrackerService;

    @GetMapping
    public ResponseEntity<StandardResponse<WaterTracker>> getTodayWater(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String date) {
        WaterTracker tracker = waterTrackerService.getTodayWater(userDetails.getUsername(), date);
        return ResponseEntity.ok(StandardResponse.success(tracker, "Water tracker retrieved"));
    }

    @PostMapping
    public ResponseEntity<StandardResponse<WaterTracker>> logWater(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> request) {

        Integer consumedMl = request.get("consumedMl") != null ? Integer.parseInt(request.get("consumedMl").toString()) : null;
        String date = request.get("date") != null ? request.get("date").toString() : null;
        Integer targetMl = request.get("targetMl") != null ? Integer.parseInt(request.get("targetMl").toString()) : null;

        if (consumedMl == null || date == null) {
            throw new IllegalArgumentException("Fields 'consumedMl' and 'date' are required");
        }

        WaterTracker tracker = waterTrackerService.logWater(userDetails.getUsername(), consumedMl, date, targetMl);
        return ResponseEntity.ok(StandardResponse.success(tracker, "Water consumption logged successfully"));
    }

    @GetMapping("/history")
    public ResponseEntity<StandardResponse<List<WaterTracker>>> getWaterHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<WaterTracker> history = waterTrackerService.getWaterHistory(userDetails.getUsername());
        return ResponseEntity.ok(StandardResponse.success(history, "Water tracker history retrieved"));
    }
}
