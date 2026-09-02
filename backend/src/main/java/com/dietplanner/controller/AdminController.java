package com.dietplanner.controller;

import com.dietplanner.dto.StandardResponse;
import com.dietplanner.model.User;
import com.dietplanner.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<StandardResponse<Page<User>>> getUsers(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<User> result = adminService.getUsers(name, page, size);
        return ResponseEntity.ok(StandardResponse.success(result, "Users list retrieved successfully"));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<StandardResponse<User>> getUserById(@PathVariable String id) {
        User user = adminService.getUserById(id);
        return ResponseEntity.ok(StandardResponse.success(user, "User details retrieved successfully"));
    }

    @GetMapping("/stats")
    public ResponseEntity<StandardResponse<Map<String, Object>>> getStats() {
        Map<String, Object> stats = adminService.getStats();
        return ResponseEntity.ok(StandardResponse.success(stats, "Platform statistics retrieved successfully"));
    }
}
