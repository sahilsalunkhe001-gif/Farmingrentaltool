package com.framingtools.rental.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Equipment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 private Integer id;
 @NotBlank private String name;
 @NotBlank private String category;
 @NotBlank private String price;
 @NotBlank private String unit;
 @NotBlank @Column(length=2048) private String image;
 @NotBlank @Column(length=1000) private String description;
 @NotBlank private String status;

 public Equipment(){}

 public Equipment(String name,String category,String price,String unit,String image,String description,String status){
  this.name=name;this.category=category;this.price=price;this.unit=unit;this.image=image;this.description=description;this.status=status;
 }

 public Integer getId(){return id;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public String getPrice(){return price;} public void setPrice(String v){price=v;}
 public String getUnit(){return unit;} public void setUnit(String v){unit=v;}
 public String getImage(){return image;} public void setImage(String v){image=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
