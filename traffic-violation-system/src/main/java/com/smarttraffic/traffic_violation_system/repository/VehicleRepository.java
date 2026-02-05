package com.smarttraffic.traffic_violation_system.repository;

import com.smarttraffic.traffic_violation_system.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle,Long> {
    Optional<Vehicle> findByVehicleNo(String vehicleNo);
    List<Vehicle> findAllByUserId(Long userId);
}
