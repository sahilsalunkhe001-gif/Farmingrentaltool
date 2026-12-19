package com.framingtools.rental.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class CatalogSeedState {
 @Id private String id;

 protected CatalogSeedState(){}

 public CatalogSeedState(String id){this.id=id;}
}
