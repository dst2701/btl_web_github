package com.btlwebnhom12.btl_web.repository;

import com.btlwebnhom12.btl_web.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {

    @Query("select oi from OrderItem oi " +
            " join fetch oi.variant v " +
            " join fetch v.product p " +
            " left join fetch v.color c " +
            " left join fetch v.size s " +
            " where oi.order.id = :orderId")
    List<OrderItem> findAllByOrderIdWithVariant(@Param("orderId") Integer orderId);
}

