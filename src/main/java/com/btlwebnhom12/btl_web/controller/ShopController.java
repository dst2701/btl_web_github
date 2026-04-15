package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.dto.ProductCardView;
import com.btlwebnhom12.btl_web.entity.Product;
import com.btlwebnhom12.btl_web.repository.ProductRepository;
import com.btlwebnhom12.btl_web.service.CartDbService;
import com.btlwebnhom12.btl_web.service.ProductImageService;
import com.btlwebnhom12.btl_web.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.stream.Collectors;

@Controller
@RequestMapping("/customer")
public class ShopController {

    private final ProductRepository productRepository;
    private final UserService userService;
    private final CartDbService cartDbService;
    private final ProductImageService productImageService;

    public ShopController(ProductRepository productRepository,
                          UserService userService,
                          CartDbService cartDbService,
                          ProductImageService productImageService) {
        this.productRepository = productRepository;
        this.userService = userService;
        this.cartDbService = cartDbService;
        this.productImageService = productImageService;
    }

    @GetMapping("/shop")
    public String shop(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "12") int size,
                       @RequestParam(value = "q", required = false) String q,
                       Model model) {

        int safePage = Math.max(0, page);
        int safeSize = Math.min(48, Math.max(6, size));

        PageRequest pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "id"));

        String query = (q == null) ? "" : q.trim();
        Page<Product> products = query.isBlank()
                ? productRepository.findAllActive(pageable)
                : productRepository.searchActiveByName(query, pageable);

        var ids = products.getContent().stream().map(Product::getId).collect(Collectors.toSet());
        var primaryByProductId = productImageService.getPrimaryImageUrls(ids);

        var cards = products.getContent().stream().map(p -> {
            ProductCardView v = new ProductCardView();
            v.setId(p.getId());
            v.setName(p.getName());
            v.setBasePrice(p.getBasePrice());
            v.setPrimaryImageUrl(primaryByProductId.get(p.getId()));
            return v;
        }).toList();

        Page<ProductCardView> cardPage = new PageImpl<>(cards, products.getPageable(), products.getTotalElements());

        var currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", cartDbService.getCartCount(currentUser));
        model.addAttribute("products", cardPage);
        model.addAttribute("q", query);
        return "customer/shop";
    }
}
