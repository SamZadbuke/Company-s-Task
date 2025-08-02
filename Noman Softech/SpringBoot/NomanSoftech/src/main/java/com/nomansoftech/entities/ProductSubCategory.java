package com.nomansoftech.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "product_subcategory")
public class ProductSubCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int subcategoryId;

    @NotNull
    private int categoryId;

    @Size(min = 1, message = "Subcategory name must not be empty")
    private String subcategoryName;

    private float price;

    private String subcategoryImagePath; // Store path or URL to image instead
    
    @NotBlank
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String categoryDescription;

    public ProductSubCategory(int subcategoryId, @NotNull int categoryId,
			@Size(min = 1, message = "Subcategory name must not be empty") String subcategoryName, float price,
			String subcategoryImagePath, @NotBlank @Size(max = 255) String categoryDescription) {
		super();
		this.subcategoryId = subcategoryId;
		this.categoryId = categoryId;
		this.subcategoryName = subcategoryName;
		this.price = price;
		this.subcategoryImagePath = subcategoryImagePath;
		this.categoryDescription = categoryDescription;
	}

	public String getCategoryDescription() {
		return categoryDescription;
	}

	public void setCategoryDescription(String categoryDescription) {
		this.categoryDescription = categoryDescription;
	}

	// Getters and Setters
    public int getSubcategoryId() {
        return subcategoryId;
    }

    public void setSubcategoryId(int subcategoryId) {
        this.subcategoryId = subcategoryId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getSubcategoryName() {
        return subcategoryName;
    }

    public void setSubcategoryName(String subcategoryName) {
        this.subcategoryName = subcategoryName;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public String getSubcategoryImagePath() {
        return subcategoryImagePath;
    }

    public void setSubcategoryImagePath(String subcategoryImagePath) {
        this.subcategoryImagePath = subcategoryImagePath;
    }

	@Override
	public String toString() {
		return "ProductSubCategory [subcategoryId=" + subcategoryId + ", categoryId=" + categoryId
				+ ", subcategoryName=" + subcategoryName + ", price=" + price + ", subcategoryImagePath="
				+ subcategoryImagePath + ", categoryDescription=" + categoryDescription + "]";
	}

    
}
