package com.smarttraffic.traffic_violation_system.repository;

import com.smarttraffic.traffic_violation_system.entity.Challan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ChallanRepository extends JpaRepository<Challan, Long> {
    // REMOVED the problematic method: List<Challan> findAllByVehicleNumber(String vehicleNumber);

    List<Challan> findAllByVehicleNo(String vehicleNo);
    Optional<Challan> findByChallanNo(String challanNo);
}