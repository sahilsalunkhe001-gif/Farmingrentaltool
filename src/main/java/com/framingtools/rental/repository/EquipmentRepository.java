package com.framingtools.rental.repository;

import com.framingtools.rental.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentRepository extends JpaRepository<Equipment,Integer>{}
