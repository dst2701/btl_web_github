package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.entity.Order;
import com.btlwebnhom12.btl_web.service.CartDbService;
import com.btlwebnhom12.btl_web.service.OrderService;
import com.btlwebnhom12.btl_web.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/customer/orders")
public class OrderController {

    private final UserService userService;
    private final CartDbService cartDbService;
    private final OrderService orderService;

    public OrderController(UserService userService, CartDbService cartDbService, OrderService orderService) {
        this.userService = userService;
        this.cartDbService = cartDbService;
        this.orderService = orderService;
    }

    @GetMapping
    public String history(Model model) {
        var currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", cartDbService.getCartCount(currentUser));
        model.addAttribute("orders", orderService.getOrdersForUser(currentUser));
        return "customer/orders";
    }

    @GetMapping("/{orderId}")
    public String invoice(@PathVariable Integer orderId, Model model) {
        var currentUser = userService.getCurrentUser();
        var order = orderService.getOrderOrThrow(orderId);
        var items = orderService.getOrderItems(orderId);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", cartDbService.getCartCount(currentUser));
        model.addAttribute("order", order);
        model.addAttribute("items", orderService.toViews(items));
        return "customer/invoice";
    }
}
