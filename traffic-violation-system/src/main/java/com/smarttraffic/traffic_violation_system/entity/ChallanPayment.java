    package com.smarttraffic.traffic_violation_system.entity;

    import jakarta.persistence.*;
    import java.time.LocalDateTime;

    @Entity
    @Table(name = "challan_payment")
    public class ChallanPayment {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "challan_id")
        private Long challanId;

        @Column(name = "razorpay_payment_id")
        private String razorpayPaymentId;

        @Column(name = "razorpay_order_id")
        private String razorpayOrderId;

        private String status; // PENDING, SUCCESS, FAILED

        @Column(name = "payment_date")
        private LocalDateTime paymentDate;

        private Double amount;

        @Column(name = "vehicle_no")
        private String vehicleNo;

        // Constructors
        public ChallanPayment() {
            this.paymentDate = LocalDateTime.now();
            this.status = "PENDING";
        }

        public ChallanPayment(Long challanId, Double amount, String vehicleNo) {
            this();
            this.challanId = challanId;
            this.amount = amount;
            this.vehicleNo = vehicleNo;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Long getChallanId() { return challanId; }
        public void setChallanId(Long challanId) { this.challanId = challanId; }

        public String getRazorpayPaymentId() { return razorpayPaymentId; }
        public void setRazorpayPaymentId(String razorpayPaymentId) { this.razorpayPaymentId = razorpayPaymentId; }

        public String getRazorpayOrderId() { return razorpayOrderId; }
        public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public LocalDateTime getPaymentDate() { return paymentDate; }
        public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }

        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }

        public String getVehicleNo() { return vehicleNo; }
        public void setVehicleNo(String vehicleNo) { this.vehicleNo = vehicleNo; }

        @Override
        public String toString() {
            return "ChallanPayment{" +
                    "id=" + id +
                    ", challanId=" + challanId +
                    ", razorpayPaymentId='" + razorpayPaymentId + '\'' +
                    ", razorpayOrderId='" + razorpayOrderId + '\'' +
                    ", status='" + status + '\'' +
                    ", amount=" + amount +
                    ", vehicleNo='" + vehicleNo + '\'' +
                    '}';
        }
    }