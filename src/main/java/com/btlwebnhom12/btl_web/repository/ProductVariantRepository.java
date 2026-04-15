package com.btlwebnhom12.btl_web.repository;

import com.btlwebnhom12.btl_web.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Integer> {

    @Query("select v from ProductVariant v join fetch v.color c join fetch v.size s where v.product.id = :productId and v.status = 'active'")
    List<ProductVariant> findActiveByProductIdWithColorSize(@Param("productId") Integer productId);

    @Query("select distinct c.colorName from ProductVariant v join v.color c where v.product.id = :productId and v.status = 'active' order by c.colorName")
    List<String> findDistinctActiveColorNamesByProductId(@Param("productId") Integer productId);

    @Query("select distinct s.sizeNumber from ProductVariant v join v.size s join v.color c where v.product.id = :productId and v.status = 'active' and c.colorName = :colorName order by s.sizeNumber")
    List<String> findDistinctActiveSizeNumbersByProductIdAndColorName(@Param("productId") Integer productId,
                                                                     @Param("colorName") String colorName);

    @Query("select v from ProductVariant v join fetch v.color c join fetch v.size s where v.product.id = :productId and v.status = 'active' and c.colorName = :colorName and s.sizeNumber = :sizeNumber")
    List<ProductVariant> findActiveByProductIdAndColorNameAndSizeNumber(@Param("productId") Integer productId,
                                                                       @Param("colorName") String colorName,
                                                                       @Param("sizeNumber") String sizeNumber);
}

