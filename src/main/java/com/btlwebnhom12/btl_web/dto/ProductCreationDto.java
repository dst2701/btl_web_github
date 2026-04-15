package com.btlwebnhom12.btl_web.dto;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductCreationDto {

    private String name;
    private Integer categoryId;
    private BigDecimal basePrice;
    private String description;

    // Image uploads
    private List<MultipartFile> imageFiles = new ArrayList<>();

    // Remote URLs
    private List<String> imageUrls = new ArrayList<>();

    // Generating the cartesian matrix of components
    private List<VariantCreationDto> variants = new ArrayList<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<MultipartFile> getImageFiles() {
        return imageFiles;
    }

    public void setImageFiles(List<MultipartFile> imageFiles) {
        this.imageFiles = imageFiles;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public List<VariantCreationDto> getVariants() {
        return variants;
    }

    public void setVariants(List<VariantCreationDto> variants) {
        this.variants = variants;
    }
}

