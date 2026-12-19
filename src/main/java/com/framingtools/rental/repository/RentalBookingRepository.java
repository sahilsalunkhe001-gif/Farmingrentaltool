package com.framingtools.rental.repository;
import com.framingtools.rental.model.RentalBooking;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RentalBookingRepository extends JpaRepository<RentalBooking,Long>{}
