package com.btlwebnhom12.btl_web.service;

import com.btlwebnhom12.btl_web.entity.ProductImage;
import com.btlwebnhom12.btl_web.repository.ProductImageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ProductImageService {

    private final ProductImageRepository productImageRepository;

    public ProductImageService(ProductImageRepository productImageRepository) {
        this.productImageRepository = productImageRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductImage> getImagesForProduct(Integer productId) {
        if (productId == null) {
            return List.of();
        }
        return productImageRepository.findAllByProductIdOrdered(productId);
    }

    /**
     * Returns map: productId -> primary image public URL (or first image if no primary).
     * The first image wins because repository query sorts: primary desc, sortOrder asc, id asc.
     */
    @Transactional(readOnly = true)
    public Map<Integer, String> getPrimaryImageUrls(Collection<Integer> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }

        List<ProductImage> images = productImageRepository.findAllByProductIdsOrdered(productIds);
        Map<Integer, String> result = new HashMap<>();

        for (ProductImage img : images) {
            if (img.getProduct() == null || img.getProduct().getId() == null) {
                continue;
            }
            Integer pid = img.getProduct().getId();
            result.putIfAbsent(pid, img.getPublicUrl());
        }

        return result;
    }
}

