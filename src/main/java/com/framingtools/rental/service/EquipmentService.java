package com.framingtools.rental.service;

import com.framingtools.rental.model.Equipment;
import com.framingtools.rental.model.CatalogSeedState;
import com.framingtools.rental.repository.CatalogSeedStateRepository;
import com.framingtools.rental.repository.EquipmentRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

@Service
public class EquipmentService implements CommandLineRunner {
 private final EquipmentRepository equipment;
 private final CatalogSeedStateRepository seedState;

 public EquipmentService(EquipmentRepository equipment,CatalogSeedStateRepository seedState){
  this.equipment=equipment;this.seedState=seedState;
 }

 @Override
 public void run(String... args){
  if(seedState.existsById("default-catalog"))return;
  if(equipment.count()==0)equipment.saveAll(List.of(
   item("Compact Farm Tractor","Tractors","₹2,500","/day","https://images.unsplash.com/photo-1530267981375-f0de937f5f13?auto=format&fit=crop&w=900&q=85","Versatile tractor for ploughing, hauling and operating farm implements."),
   item("Utility Tractor","Tractors","₹3,500","/day","https://images.unsplash.com/photo-1590682680695-43b964a3ae17?auto=format&fit=crop&w=900&q=85","Higher-capacity tractor for field work, transport and PTO equipment."),
   item("Rotary Tiller","Tillage","₹900","/day","https://images.unsplash.com/photo-1589923188900-85dae523342b?auto=format&fit=crop&w=900&q=85","Prepares seedbeds by breaking, mixing and levelling soil."),
   item("Disc Harrow","Tillage","₹1,200","/day","https://images.unsplash.com/photo-1592982537447-6f2a6a0c7a4a?auto=format&fit=crop&w=900&q=85","Cuts and breaks crop residue and compacted soil before sowing."),
   item("Seed Drill","Sowing","₹1,500","/day","https://images.unsplash.com/photo-1627920769541-daa6e7b5b8b2?auto=format&fit=crop&w=900&q=85","Places seeds at a consistent depth and spacing for uniform germination."),
   item("Mechanical Transplanter","Sowing","₹1,800","/day","https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&w=900&q=85","Speeds up transplanting of seedlings across prepared beds."),
   item("Mini Combine Harvester","Harvesting","₹5,500","/day","https://images.unsplash.com/photo-1572246290907-47e3a5ea6e3b?auto=format&fit=crop&w=900&q=85","Compact harvesting machine for cutting, threshing and cleaning grain."),
   item("Crop Reaper","Harvesting","₹1,000","/day","https://images.unsplash.com/photo-1499529112087-3cb3b73cec95?auto=format&fit=crop&w=900&q=85","Efficiently cuts standing cereal crops for easier collection."),
   item("Self-Propelled Sprayer","Crop Protection","₹2,000","/day","https://images.unsplash.com/photo-1500937386664-56d1dfef3854?auto=format&fit=crop&w=900&q=85","Applies crop protection products evenly across large fields."),
   item("Knapsack Power Sprayer","Crop Protection","₹450","/day","https://images.unsplash.com/photo-1560493676-04071c5f467b?auto=format&fit=crop&w=900&q=85","Portable powered sprayer for targeted pesticide and foliar applications."),
   item("Drip Irrigation Kit","Irrigation","₹700","/day","https://images.unsplash.com/photo-1523742813761-4a1e5eea6f0f?auto=format&fit=crop&w=900&q=85","Complete drip setup for efficient watering of rows and orchards."),
   item("Farm Utility Trailer","Transport","₹800","/day","https://images.unsplash.com/photo-1595117622903-2a1c4e0d7f30?auto=format&fit=crop&w=900&q=85","Hauls produce, fodder, fertilizer and farm equipment.")
  ));
  seedState.save(new CatalogSeedState("default-catalog"));
 }

 private Equipment item(String name,String category,String price,String unit,String image,String description){
  return new Equipment(name,category,price,unit,image,description,"Available");
 }

 public List<Equipment> all(){return equipment.findAll();}
 public Optional<Equipment> find(int id){return equipment.findById(id);}
 public List<String> categories(){return equipment.findAll().stream().map(Equipment::getCategory).distinct().toList();}
 public Equipment save(Equipment item){return equipment.save(item);}
 public void delete(int id){equipment.deleteById(id);}
}
