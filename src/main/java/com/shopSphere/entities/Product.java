package com.shopSphere.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Entity
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    private String name;
    @Positive
    private double price;
    @Column(nullable = false)
    private String brand;
    @Column(nullable = false)
    private String category;
    private String subCategory;
    private String description;


}
