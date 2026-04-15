package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.service.CartDbService;
import com.btlwebnhom12.btl_web.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/customer")
public class SaleController {

    private final UserService userService;
    private final CartDbService cartDbService;

    public SaleController(UserService userService, CartDbService cartDbService) {
        this.userService = userService;
        this.cartDbService = cartDbService;
    }

    @GetMapping("/sale")
    public String sale(Model model) {
        var currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", cartDbService.getCartCount(currentUser));
        return "customer/sale";
    }
}
