package com.btlwebnhom12.btl_web.repository;

import com.btlwebnhom12.btl_web.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ProductImageRepository extends JpaRepository<ProductImage, Integer> {

    @Query("select pi from ProductImage pi where pi.product.id = :productId order by pi.primary desc, pi.sortOrder asc, pi.id asc")
    List<ProductImage> findAllByProductIdOrdered(@Param("productId") Integer productId);

    @Query("select pi from ProductImage pi where pi.product.id in :productIds order by pi.product.id asc, pi.primary desc, pi.sortOrder asc, pi.id asc")
    List<ProductImage> findAllByProductIdsOrdered(@Param("productIds") Collection<Integer> productIds);
}

