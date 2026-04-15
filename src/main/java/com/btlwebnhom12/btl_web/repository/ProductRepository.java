package com.btlwebnhom12.btl_web.repository;

import com.btlwebnhom12.btl_web.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    @Query("select p from Product p where p.status = com.btlwebnhom12.btl_web.entity.Product.Status.active order by p.id desc")
    Page<Product> findAllActive(Pageable pageable);

    @Query("select p from Product p where p.status = com.btlwebnhom12.btl_web.entity.Product.Status.active order by p.id desc")
    List<Product> findTrending(Pageable pageable);

    @Query("select p from Product p where p.status = com.btlwebnhom12.btl_web.entity.Product.Status.active and lower(p.name) like lower(concat('%', :q, '%')) order by p.id desc")
    Page<Product> searchActiveByName(@Param("q") String q, Pageable pageable);

    @Modifying
    @Transactional
    @Query("update Product p set p.category = null where p.category.id = :categoryId")
    void setCategoryNullByCategoryId(@Param("categoryId") Integer categoryId);
}
