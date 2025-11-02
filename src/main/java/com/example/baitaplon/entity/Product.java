package com.example.baitaplon.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private double price;

    // Thêm hai thuộc tính mới
    private String imagePath;
    private String hashValue;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;
}