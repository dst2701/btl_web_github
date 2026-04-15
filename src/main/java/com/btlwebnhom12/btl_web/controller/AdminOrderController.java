package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.repository.OrderRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import com.btlwebnhom12.btl_web.entity.Order;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderRepository orderRepository;

    public AdminOrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping({"", "/"})
    public String listOrders(Model model) {
        model.addAttribute("orders", orderRepository.findAll());
        return "admin/order_list";
    }

    @PostMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable("id") Integer id, @RequestParam("status") Order.Status status) {
        orderRepository.findById(id).ifPresent(order -> {
            order.setStatus(status);
            orderRepository.save(order);
        });
        return "redirect:/admin/orders";
    }
}
