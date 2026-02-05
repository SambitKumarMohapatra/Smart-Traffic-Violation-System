package com.smarttraffic.traffic_violation_system.controller;


import com.razorpay.Order;
import com.smarttraffic.traffic_violation_system.dto.RazorpayOrderRequest;
import com.smarttraffic.traffic_violation_system.entity.ChallanPayment;
import com.smarttraffic.traffic_violation_system.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Optional;
import com.smarttraffic.traffic_violation_system.entity.ChallanPayment;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) { this.paymentService = paymentService; }

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestBody RazorpayOrderRequest req) {
        try {
            Map<String, Object> orderData = paymentService.createRazorpayOrder(req.getChallanId());
            return ResponseEntity.ok(orderData);
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String,String> body) {
        try {
            Long challanId = Long.parseLong(body.get("challanId"));
            String razorpayPaymentId = body.get("razorpay_payment_id");
            String razorpayOrderId = body.get("razorpay_order_id");
            String razorpaySignature = body.get("razorpay_signature");
            boolean ok = paymentService.verifyAndMarkPaid(challanId, razorpayPaymentId, razorpayOrderId, razorpaySignature);
            if (ok) return ResponseEntity.ok("Payment verified and challan marked PAID");
            else return ResponseEntity.badRequest().body("Verification failed");
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }



    // Add these methods to your existing PaymentController class
    @GetMapping("/status/{challanId}")
    public ResponseEntity<?> getPaymentStatus(@PathVariable Long challanId) {
        try {
            String status = paymentService.getPaymentStatus(challanId);
            return ResponseEntity.ok(Map.of(
                    "challanId", challanId,
                    "paymentStatus", status
            ));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @GetMapping("/details/{challanId}")
    public ResponseEntity<?> getPaymentDetails(@PathVariable Long challanId) {
        try {
            Optional<ChallanPayment> paymentDetails = paymentService.getPaymentDetails(challanId);
            if (paymentDetails.isPresent()) {
                return ResponseEntity.ok(paymentDetails.get());
            } else {
                return ResponseEntity.ok(Map.of("message", "No payment record found for this challan"));
            }
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}

