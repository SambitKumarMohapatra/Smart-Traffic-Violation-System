
package com.smarttraffic.traffic_violation_system.service;

import com.smarttraffic.traffic_violation_system.config.RazorpayConfig;
import java.util.HashMap;
import java.util.Map;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.smarttraffic.traffic_violation_system.entity.Challan;
import com.smarttraffic.traffic_violation_system.entity.ChallanPayment;
import com.smarttraffic.traffic_violation_system.repository.ChallanRepository;
import com.smarttraffic.traffic_violation_system.repository.ChallanPaymentRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.fasterxml.jackson.databind.type.LogicalType.Map;
    @Service
    @Transactional
    public class PaymentService {
        private final ChallanRepository challanRepository;
        private final ChallanPaymentRepository challanPaymentRepository;
        private final RazorpayConfig razorpayConfig; // Add this
        private RazorpayClient razorpayClient;

        public PaymentService(ChallanRepository challanRepository,
                              ChallanPaymentRepository challanPaymentRepository,
                              RazorpayConfig razorpayConfig) { // Add this parameter
            this.challanRepository = challanRepository;
            this.challanPaymentRepository = challanPaymentRepository;
            this.razorpayConfig = razorpayConfig;
            initializeRazorpay();
        }

        private void initializeRazorpay() {
            try {
                System.out.println("🔑 Initializing Razorpay with Key: " + razorpayConfig.getKeyId());
                this.razorpayClient = new RazorpayClient(razorpayConfig.getKeyId(), razorpayConfig.getKeySecret());
                System.out.println("✅ Razorpay client initialized");
            } catch (RazorpayException e) {
                System.out.println("❌ Razorpay init failed: " + e.getMessage());
                e.printStackTrace();
            }
        }

        public Map<String, Object> createRazorpayOrder(Long challanId) throws RazorpayException {
            Optional<Challan> challanOpt = challanRepository.findById(challanId);
            if (challanOpt.isEmpty()) {
                throw new RuntimeException("Challan not found");
            }

            Challan challan = challanOpt.get();

            // Check if challan is already paid
            if ("PAID".equals(challan.getStatus())) {
                throw new RuntimeException("Challan is already paid");
            }

            // Convert amount to paise
            int amountPaise = (int) (challan.getAmount() * 100);

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", challan.getChallanNo());
            orderRequest.put("payment_capture", 1);

            System.out.println("Creating Razorpay order for challan: " + challanId + ", amount: " + amountPaise + " paise");

            // Create payment record
            ChallanPayment payment = new ChallanPayment(challanId, challan.getAmount(), challan.getVehicleNo());
            payment.setStatus("PENDING");
            challanPaymentRepository.save(payment);

            Order order = razorpayClient.orders.create(orderRequest);

            // Return Map instead of Order object
            Map<String, Object> response = new HashMap<>();
            response.put("orderId", order.get("id"));
            response.put("amount", order.get("amount"));
            response.put("currency", order.get("currency"));
            response.put("key", razorpayConfig.getKeyId()); // ← FIX: Use razorpayConfig instead of razorpayKeyId

            return response;
        }

    public boolean verifyAndMarkPaid(Long challanId, String razorpayPaymentId, String razorpayOrderId, String razorpaySignature) {
        try {
            Optional<Challan> challanOpt = challanRepository.findById(challanId);
            if (challanOpt.isEmpty()) {
                throw new RuntimeException("Challan not found");
            }

            Challan challan = challanOpt.get();

            // Update challan status
            challan.setStatus("PAID");
            challanRepository.save(challan);

            // Update payment record
            Optional<ChallanPayment> paymentOpt = challanPaymentRepository.findByChallanId(challanId);
            if (paymentOpt.isPresent()) {
                ChallanPayment payment = paymentOpt.get();
                payment.setRazorpayPaymentId(razorpayPaymentId);
                payment.setRazorpayOrderId(razorpayOrderId);
                payment.setStatus("SUCCESS");
                challanPaymentRepository.save(payment);
            } else {
                // Create new payment record if not exists
                ChallanPayment payment = new ChallanPayment(challanId, challan.getAmount(), challan.getVehicleNo());
                payment.setRazorpayPaymentId(razorpayPaymentId);
                payment.setRazorpayOrderId(razorpayOrderId);
                payment.setStatus("SUCCESS");
                challanPaymentRepository.save(payment);
            }

            System.out.println("✅ Payment verified and marked as PAID for challan: " + challanId);
            return true;

        } catch (Exception e) {
            System.out.println("❌ Error verifying payment: " + e.getMessage());
            return false;
        }
    }

    public String getRazorpayKeyId() {
        return razorpayConfig.getKeyId();
    }

    // Get payment status for a challan
    public String getPaymentStatus(Long challanId) {
        Optional<ChallanPayment> paymentOpt = challanPaymentRepository.findByChallanId(challanId);
        return paymentOpt.map(ChallanPayment::getStatus).orElse("NO_PAYMENT");
    }

    // Get payment details for a challan
    public Optional<ChallanPayment> getPaymentDetails(Long challanId) {
        return challanPaymentRepository.findByChallanId(challanId);
    }
}