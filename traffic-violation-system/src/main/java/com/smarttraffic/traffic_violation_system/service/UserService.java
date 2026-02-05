package com.smarttraffic.traffic_violation_system.service;

import com.smarttraffic.traffic_violation_system.dto.RegisterRequest;
import com.smarttraffic.traffic_violation_system.entity.AppUser;
import com.smarttraffic.traffic_violation_system.entity.Vehicle;
import com.smarttraffic.traffic_violation_system.repository.UserRepository;
import com.smarttraffic.traffic_violation_system.repository.VehicleRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, VehicleRepository vehicleRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUser register(RegisterRequest rq) {
        if (userRepository.findByEmail(rq.getEmail()).isPresent()) {
            throw new RuntimeException("Email Already Registered");
        }
        AppUser user = new AppUser();
        user.setName(rq.getName());
        user.setEmail(rq.getEmail());
        user.setMobile(rq.getMobile());
        user.setPasswordHash(passwordEncoder.encode(rq.getPassword()));
        user.setRole("ROLE_USER"); // Ensure ROLE_ prefix
        AppUser saved = userRepository.save(user);

        if (rq.getVehicleNumbers() != null) {
            for (String vn : rq.getVehicleNumbers()) {
                if (vn == null || vn.isBlank()) continue;
                String vehicleNo = vn.trim().toUpperCase();
                if (vehicleRepository.findByVehicleNo(vehicleNo).isPresent()) continue;
                Vehicle v = new Vehicle();
                v.setVehicleNo(vehicleNo); // FIXED: Use setVehicleNo
                v.setUser(saved);
                vehicleRepository.save(v);
            }
        }
        return saved;
    }
}