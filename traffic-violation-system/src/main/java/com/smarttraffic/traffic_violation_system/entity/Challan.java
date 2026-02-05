package com.smarttraffic.traffic_violation_system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "challan")
public class Challan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, name = "challan_no")
    private String challanNo;

    @Column(name = "vehicle_no")
    private String vehicleNo;

    @Column(name = "vehicle_type") // ADD THIS MISSING ANNOTATION
    private String vehicleType;

    @Column(name = "violation_type")
    private String violationType;

    private Double amount;

    @Column(name = "issued_at")
    private LocalDateTime issuedAt;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    private String status; // PENDING, PAID, COURT

    @Column(name = "issuing_officer")
    private String issuingOfficer;

    private String location;
    private String notes;

    public Challan() {
        this.issuedAt = LocalDateTime.now();
        this.status = "PENDING";
    }

    // Add toString method for debugging
    @Override
    public String toString() {
        return "Challan{" +
                "id=" + id +
                ", challanNo='" + challanNo + '\'' +
                ", vehicleNo='" + vehicleNo + '\'' +
                ", vehicleType='" + vehicleType + '\'' +
                ", violationType='" + violationType + '\'' +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                '}';
    }

    // Getters and setters (keep your existing ones)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getChallanNo() { return challanNo; }
    public void setChallanNo(String challanNo) { this.challanNo = challanNo; }

    public String getVehicleNo() { return vehicleNo; }
    public void setVehicleNo(String vehicleNo) { this.vehicleNo = vehicleNo; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getViolationType() { return violationType; }
    public void setViolationType(String violationType) { this.violationType = violationType; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getIssuingOfficer() { return issuingOfficer; }
    public void setIssuingOfficer(String issuingOfficer) { this.issuingOfficer = issuingOfficer; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}