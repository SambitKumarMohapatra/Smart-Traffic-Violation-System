package com.smarttraffic.traffic_violation_system.controller;

import com.smarttraffic.traffic_violation_system.entity.Challan;
import com.smarttraffic.traffic_violation_system.repository.ChallanRepository;
import com.smarttraffic.traffic_violation_system.repository.UserRepository;
import com.smarttraffic.traffic_violation_system.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final ChallanRepository challanRepository;
    private final UserRepository userRepository;

    public AdminController(AdminService adminService, ChallanRepository challanRepository, UserRepository userRepository) {
        this.adminService = adminService;
        this.challanRepository = challanRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/challans")
    public ResponseEntity<?> createChallan(@RequestBody Challan challan) {
        try {
            System.out.println("=== CHALLAN CREATION REQUEST ===");
            System.out.println("Received challan: " + challan);

            Challan created = adminService.createChallan(challan);

            System.out.println("Challan created successfully with ID: " + created.getId());
            System.out.println("=================================");

            return ResponseEntity.ok(created);

        } catch (Exception e) {
            System.out.println("ERROR in controller: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error creating challan: " + e.getMessage());
        }
    }

    @GetMapping("/debug-db")
    public ResponseEntity<?> debugDatabase() {
        Map<String, Object> debugInfo = new HashMap<>();

        // Count records in each table
        long challanCount = challanRepository.count();
        long userCount = userRepository.count();

        debugInfo.put("challanCount", challanCount);
        debugInfo.put("userCount", userCount);

        // Get all challans
        List<Challan> allChallans = challanRepository.findAll();
        debugInfo.put("allChallans", allChallans);

        System.out.println("=== DATABASE DEBUG ===");
        System.out.println("Challan count: " + challanCount);
        System.out.println("User count: " + userCount);
        System.out.println("All challans: " + allChallans);
        System.out.println("======================");

        return ResponseEntity.ok(debugInfo);
    }

    @PutMapping("/challans/{id}")
    public Challan updateChallan(@PathVariable Long id, @RequestBody Challan challan) {
        return adminService.updateChallan(id, challan);
    }

    @GetMapping("/challans")
    public List<Challan> listChallans() {
        return adminService.findAll();
    }

    @GetMapping("/challans/search")
    public List<Challan> searchByVehicle(@RequestParam String vehicle) {
        System.out.println("Search request for vehicle: " + vehicle);
        return adminService.findByVehicle(vehicle);
    }



}