package com.smarttraffic.traffic_violation_system.service;

import com.smarttraffic.traffic_violation_system.entity.Challan;
import com.smarttraffic.traffic_violation_system.repository.ChallanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AdminService {
    private final ChallanRepository challanRepository;

    public AdminService(ChallanRepository challanRepository) {
        this.challanRepository = challanRepository;
    }

    public Challan createChallan(Challan challan) {
        try {
            System.out.println("=== CREATING CHALLAN ===");
            System.out.println("Input challan: " + challan);

            // Generate unique challan number if not provided
            if (challan.getChallanNo() == null || challan.getChallanNo().isBlank()) {
                String challanNo = "CH" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                challan.setChallanNo(challanNo);
                System.out.println("Generated challanNo: " + challanNo);
            }

            // Set default values
            if (challan.getIssuedAt() == null) {
                challan.setIssuedAt(LocalDateTime.now());
                System.out.println("Set issuedAt: " + challan.getIssuedAt());
            }
            if (challan.getStatus() == null) {
                challan.setStatus("PENDING");
                System.out.println("Set status: PENDING");
            }
            if (challan.getVehicleNo() != null) {
                challan.setVehicleNo(challan.getVehicleNo().trim().toUpperCase());
                System.out.println("Normalized vehicleNo: " + challan.getVehicleNo());
            }

            // Set default vehicle type if not provided
            if (challan.getVehicleType() == null) {
                challan.setVehicleType("CAR");
            }

            // Save to database
            System.out.println("Saving challan to database...");
            Challan savedChallan = challanRepository.save(challan);
            System.out.println("Challan saved successfully with ID: " + savedChallan.getId());
            System.out.println("Saved challan: " + savedChallan);
            System.out.println("=========================");

            return savedChallan;

        } catch (Exception e) {
            System.out.println("ERROR creating challan: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to create challan: " + e.getMessage(), e);
        }
    }

    public List<Challan> findByVehicle(String vehicleNumber) {
        String vehicleNo = vehicleNumber.trim().toUpperCase();
        System.out.println("Searching challans for vehicle: " + vehicleNo);
        List<Challan> challans = challanRepository.findAllByVehicleNo(vehicleNo);
        System.out.println("Found " + challans.size() + " challans");
        return challans;
    }

    public List<Challan> findAll() {
        List<Challan> challans = challanRepository.findAll();
        System.out.println("Found all challans: " + challans.size());
        return challans;
    }

    public Optional<Challan> findById(Long id) {
        return challanRepository.findById(id);
    }

    public Challan updateChallan(Long id, Challan challanData) {
        Optional<Challan> optionalChallan = challanRepository.findById(id);
        if (optionalChallan.isPresent()) {
            Challan existingChallan = optionalChallan.get();

            // Update fields if provided
            if (challanData.getViolationType() != null) {
                existingChallan.setViolationType(challanData.getViolationType());
            }
            if (challanData.getAmount() != null) {
                existingChallan.setAmount(challanData.getAmount());
            }
            if (challanData.getDueDate() != null) {
                existingChallan.setDueDate(challanData.getDueDate());
            }
            if (challanData.getStatus() != null) {
                existingChallan.setStatus(challanData.getStatus());
            }
            if (challanData.getIssuingOfficer() != null) {
                existingChallan.setIssuingOfficer(challanData.getIssuingOfficer());
            }
            if (challanData.getLocation() != null) {
                existingChallan.setLocation(challanData.getLocation());
            }
            if (challanData.getNotes() != null) {
                existingChallan.setNotes(challanData.getNotes());
            }

            return challanRepository.save(existingChallan);
        }
        throw new RuntimeException("Challan not found with id: " + id);
    }
}