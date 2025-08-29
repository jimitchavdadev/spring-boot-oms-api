package com.infoware.assignment.repository;

import com.infoware.assignment.model.Order;
import com.infoware.assignment.model.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    @Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi JOIN oi.product p WHERE p.supplier.id = :supplierId")
    List<Order> findOrdersBySupplierId(Integer supplierId);

    List<Order> findByBuyerId(Integer buyerId);

    // New method for analytics
    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> countOrdersByStatus();
}
