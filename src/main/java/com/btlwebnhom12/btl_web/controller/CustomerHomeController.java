package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.dto.ProductCardView;
import com.btlwebnhom12.btl_web.service.CartDbService;
import com.btlwebnhom12.btl_web.service.ProductImageService;
import com.btlwebnhom12.btl_web.service.ProductService;
import com.btlwebnhom12.btl_web.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/customer")
public class CustomerHomeController {

    private final ProductService productService;
    private final UserService userService;
    private final CartDbService cartDbService;
    private final ProductImageService productImageService;

    public CustomerHomeController(ProductService productService,
                                  UserService userService,
                                  CartDbService cartDbService,
                                  ProductImageService productImageService) {
        this.productService = productService;
        this.userService = userService;
        this.cartDbService = cartDbService;
        this.productImageService = productImageService;
    }

    @GetMapping("/home")
    public String home(Model model) {
        var currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", cartDbService.getCartCount(currentUser));

        var trending = productService.getTrendingProducts(4);
        var ids = trending.stream().map(p -> p.getId()).collect(Collectors.toSet());
        var primaryByProductId = productImageService.getPrimaryImageUrls(ids);

        List<ProductCardView> cards = trending.stream().map(p -> {
            ProductCardView v = new ProductCardView();
            v.setId(p.getId());
            v.setName(p.getName());
            v.setBasePrice(p.getBasePrice());
            v.setPrimaryImageUrl(primaryByProductId.get(p.getId()));
            return v;
        }).toList();

        model.addAttribute("trendingProducts", cards);
        return "customer/home";
    }
}
