package com.btlwebnhom12.btl_web.repository;

import com.btlwebnhom12.btl_web.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Integer> {

    Optional<CartItem> findByCart_IdAndVariant_Id(Integer cartId, Integer variantId);

    @Query("select ci from CartItem ci " +
            " join fetch ci.variant v" +
            " join fetch v.product p" +
            " left join fetch v.color c" +
            " left join fetch v.size s" +
            " where ci.cart.id = :cartId order by ci.id desc")
    List<CartItem> findAllByCartIdWithVariant(@Param("cartId") Integer cartId);

    @Query("select coalesce(sum(ci.quantity), 0) from CartItem ci where ci.cart.id = :cartId")
    int sumQuantityByCartId(@Param("cartId") Integer cartId);
}
