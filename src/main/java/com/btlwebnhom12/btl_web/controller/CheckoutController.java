package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.service.CartDbService;
import com.btlwebnhom12.btl_web.service.OrderService;
import com.btlwebnhom12.btl_web.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/customer/checkout")
public class CheckoutController {

    private final CartDbService cartDbService;
    private final UserService userService;
    private final OrderService orderService;

    public CheckoutController(CartDbService cartDbService, UserService userService, OrderService orderService) {
        this.cartDbService = cartDbService;
        this.userService = userService;
        this.orderService = orderService;
    }

    @GetMapping
    public String viewCheckout(@RequestParam(value = "variantIds", required = false) String variantIds,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        var currentUser = userService.getCurrentUser();

        List<Integer> ids = parseVariantIds(variantIds);
        if (ids.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select items to checkout.");
            return "redirect:/customer/cart";
        }

        var allItems = cartDbService.getItems(currentUser);
        var selected = allItems.stream().filter(i -> ids.contains(i.getVariantId())).toList();

        if (selected.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Selected items not found in cart.");
            return "redirect:/customer/cart";
        }

        BigDecimal total = BigDecimal.ZERO;
        for (var it : selected) {
            total = total.add(it.getLineTotal());
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", cartDbService.getCartCount(currentUser));
        model.addAttribute("items", selected);
        model.addAttribute("totalAmount", total);
        model.addAttribute("variantIds", String.join(",", ids.stream().map(String::valueOf).toList()));
        return "customer/checkout";
    }

    @PostMapping
    public String placeOrder(@RequestParam("variantIds") String variantIds,
                             RedirectAttributes redirectAttributes) {
        var currentUser = userService.getCurrentUser();
        List<Integer> ids = parseVariantIds(variantIds);

        Integer orderId = orderService.checkoutSelected(currentUser, ids);
        redirectAttributes.addFlashAttribute("successMessage", "Checkout successful.");
        return "redirect:/customer/orders/" + orderId;
    }

    private List<Integer> parseVariantIds(String variantIds) {
        if (variantIds == null || variantIds.isBlank()) {
            return List.of();
        }
        return Arrays.stream(variantIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .map(Integer::valueOf)
                .distinct()
                .collect(Collectors.toList());
    }
}

