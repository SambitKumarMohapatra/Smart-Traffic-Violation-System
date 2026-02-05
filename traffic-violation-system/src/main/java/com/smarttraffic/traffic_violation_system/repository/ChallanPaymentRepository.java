package com.smarttraffic.traffic_violation_system.repository;

import com.smarttraffic.traffic_violation_system.entity.ChallanPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ChallanPaymentRepository extends JpaRepository<ChallanPayment, Long> {

    Optional<ChallanPayment> findByChallanId(Long challanId);

    List<ChallanPayment> findByVehicleNo(String vehicleNo);

    List<ChallanPayment> findByStatus(String status);

    Optional<ChallanPayment> findByRazorpayPaymentId(String razorpayPaymentId);

    Optional<ChallanPayment> findByRazorpayOrderId(String razorpayOrderId);
}