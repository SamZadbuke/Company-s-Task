package com.nomansoftech.entities;


import java.sql.Timestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "product_category")
public class ProductCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int categoryId;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String categoryName;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String categoryDescription;

    @Size(max = 255)
    @Column(length = 255)
    private String categoryImageName;
    
    private Timestamp registeredAt;
    private Timestamp lastModifiedAt;

    public ProductCategory() {}

    public ProductCategory(int categoryId, String categoryName, String categoryDescription, String categoryImageName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.categoryDescription = categoryDescription;
        this.categoryImageName = categoryImageName;
    }

    @PrePersist
    public void prePersist() {
        if (this.categoryImageName == null || this.categoryImageName.trim().isEmpty()) {
            this.categoryImageName = "default.jpg";
        }
    }

    // Getters and setters

    @Override
    public String toString() {
        return "ProductCategory [categoryId=" + categoryId + ", categoryName=" + categoryName +
               ", categoryDescription=" + categoryDescription + ", categoryImageName=" + categoryImageName + "]";
    }
}
