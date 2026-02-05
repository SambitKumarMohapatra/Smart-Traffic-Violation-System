package com.smarttraffic.traffic_violation_system.controller;


import com.smarttraffic.traffic_violation_system.entity.Challan;
import com.smarttraffic.traffic_violation_system.repository.ChallanRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final ChallanRepository challanRepository;

    public UserController(ChallanRepository challanRepository) {
        this.challanRepository = challanRepository;
    }

    // Any user can search any vehicle's challans
    @GetMapping("/challans")
    public List<Challan> searchChallan(@RequestParam String vehicle) {
        return challanRepository.findAllByVehicleNo(vehicle.trim().toUpperCase());
    }
}

