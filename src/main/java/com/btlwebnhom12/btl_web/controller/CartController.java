package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.service.CartDbService;
import com.btlwebnhom12.btl_web.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/customer/cart")
public class CartController {

    private final CartDbService cartDbService;
    private final UserService userService;

    public CartController(CartDbService cartDbService, UserService userService) {
        this.cartDbService = cartDbService;
        this.userService = userService;
    }

    @GetMapping
    public String viewCart(Model model) {
        var currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", cartDbService.getCartCount(currentUser));
        model.addAttribute("items", cartDbService.getItems(currentUser));

        // Default: no selection => total = 0 (as requested)
        model.addAttribute("selectedVariantIds", List.of());
        model.addAttribute("selectedVariantIdsCsv", "");
        model.addAttribute("selectedTotalAmount", BigDecimal.ZERO);

        return "customer/cart";
    }

    @PostMapping("/selection")
    public String updateSelection(@RequestParam(value = "variantIds", required = false) List<Integer> variantIds,
                                  Model model) {
        var currentUser = userService.getCurrentUser();
        var items = cartDbService.getItems(currentUser);

        List<Integer> selected = (variantIds == null) ? List.of() : variantIds.stream().distinct().toList();

        BigDecimal total = BigDecimal.ZERO;
        for (var it : items) {
            if (selected.contains(it.getVariantId())) {
                total = total.add(it.getLineTotal());
            }
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", cartDbService.getCartCount(currentUser));
        model.addAttribute("items", items);
        model.addAttribute("selectedVariantIds", selected);
        model.addAttribute("selectedVariantIdsCsv", selected.stream().map(String::valueOf).collect(Collectors.joining(",")));
        model.addAttribute("selectedTotalAmount", total);

        return "customer/cart";
    }

    @PostMapping("/add-variant")
    public String addVariant(@RequestParam("variantId") Integer variantId,
                             @RequestParam(value = "qty", defaultValue = "1") int qty,
                             @RequestParam(value = "redirect", defaultValue = "/customer/cart") String redirect,
                             RedirectAttributes redirectAttributes) {

        var currentUser = userService.getCurrentUser();
        cartDbService.addVariant(currentUser, variantId, qty);
        redirectAttributes.addFlashAttribute("successMessage", "Added to cart.");
        return "redirect:" + redirect;
    }

    /**
     * Backward compatible endpoint (old templates may still post productId).
     * Now it just redirects user to product detail to choose size/color.
     */
    @PostMapping("/add")
    public String add(@RequestParam("productId") Integer productId,
                      RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", "Please choose color & size first.");
        return "redirect:/customer/products/" + productId;
    }

    @PostMapping("/update")
    public String update(@RequestParam("variantId") Integer variantId,
                         @RequestParam("qty") int qty) {
        var currentUser = userService.getCurrentUser();
        cartDbService.updateQuantityByVariant(currentUser, variantId, qty);
        return "redirect:/customer/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam("variantId") Integer variantId) {
        var currentUser = userService.getCurrentUser();
        cartDbService.removeVariant(currentUser, variantId);
        return "redirect:/customer/cart";
    }
}
