package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.entity.Order;
import com.btlwebnhom12.btl_web.repository.OrderRepository;
import com.btlwebnhom12.btl_web.repository.ProductRepository;
import com.btlwebnhom12.btl_web.repository.UserRepository;
import com.btlwebnhom12.btl_web.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminHomeController {

    private final UserService userService;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public AdminHomeController(UserService userService, ProductRepository productRepository, OrderRepository orderRepository, UserRepository userRepository) {
        this.userService = userService;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @GetMapping({"", "/", "/home"})
    public String home(Model model) {
        var currentUser = userService.getCurrentUser();

        long totalProducts = productRepository.count();
        long totalOrders = orderRepository.count();
        long totalCustomers = userRepository.count(); // could be refined by role if needed
        long pendingOrders = orderRepository.countByStatus(Order.Status.pending);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("stats", Map.of(
                "totalProducts", totalProducts,
                "totalOrders", totalOrders,
                "totalCustomers", totalCustomers,
                "pendingOrders", pendingOrders
        ));

        return "admin/home";
    }
}
