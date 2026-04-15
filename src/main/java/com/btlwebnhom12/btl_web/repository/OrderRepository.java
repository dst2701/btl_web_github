package com.btlwebnhom12.btl_web.repository;
import com.btlwebnhom12.btl_web.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findAllByUser_IdOrderByIdDesc(Integer userId);

    @Query("select count(o) from Order o where o.status = :status")
    long countByStatus(@Param("status") Order.Status status);
}
