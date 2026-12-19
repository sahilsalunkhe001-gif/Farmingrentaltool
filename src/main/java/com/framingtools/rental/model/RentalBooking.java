package com.framingtools.rental.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
public class RentalBooking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank private String customerName;
 @NotBlank @Email private String email;
 @NotBlank private String phone;
 @NotBlank private String equipmentName;
 @NotNull private LocalDate startDate;
 @NotNull private LocalDate endDate;
 @NotBlank private String deliveryAddress;
 @Column(length=1000) private String notes;
 private String status="PENDING";
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;} public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getEquipmentName(){return equipmentName;} public void setEquipmentName(String v){equipmentName=v;}
 public LocalDate getStartDate(){return startDate;} public void setStartDate(LocalDate v){startDate=v;} public LocalDate getEndDate(){return endDate;} public void setEndDate(LocalDate v){endDate=v;}
 public String getDeliveryAddress(){return deliveryAddress;} public void setDeliveryAddress(String v){deliveryAddress=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}