package com.dietplanner.controller;

import com.dietplanner.dto.StandardResponse;
import com.dietplanner.model.Progress;
import com.dietplanner.service.ProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/progress")
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    @GetMapping
    public ResponseEntity<StandardResponse<List<Progress>>> getProgressHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<Progress> history = progressService.getProgressHistory(userDetails.getUsername());
        return ResponseEntity.ok(StandardResponse.success(history, "Progress history retrieved"));
    }

    @PostMapping
    public ResponseEntity<StandardResponse<Progress>> logProgress(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> request) {
        
        Double weight = request.get("weight") != null ? Double.parseDouble(request.get("weight").toString()) : null;
        Double caloriesConsumed = request.get("caloriesConsumed") != null ? Double.parseDouble(request.get("caloriesConsumed").toString()) : 0.0;
        String date = request.get("date") != null ? request.get("date").toString() : null;

        if (weight == null || date == null) {
            throw new IllegalArgumentException("Fields 'weight' and 'date' are required");
        }

        Progress progress = progressService.logProgress(userDetails.getUsername(), weight, caloriesConsumed, date);
        return ResponseEntity.ok(StandardResponse.success(progress, "Progress logged successfully"));
    }
}
