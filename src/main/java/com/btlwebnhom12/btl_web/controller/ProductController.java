package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.entity.Product;
import com.btlwebnhom12.btl_web.entity.ProductVariant;
import com.btlwebnhom12.btl_web.repository.ProductRepository;
import com.btlwebnhom12.btl_web.repository.ProductVariantRepository;
import com.btlwebnhom12.btl_web.service.CartDbService;
import com.btlwebnhom12.btl_web.service.ProductImageService;
import com.btlwebnhom12.btl_web.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/customer")
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final UserService userService;
    private final CartDbService cartDbService;
    private final ProductImageService productImageService;

    public ProductController(ProductRepository productRepository,
                             ProductVariantRepository productVariantRepository,
                             UserService userService,
                             CartDbService cartDbService,
                             ProductImageService productImageService) {
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.userService = userService;
        this.cartDbService = cartDbService;
        this.productImageService = productImageService;
    }

    @GetMapping("/products/{productId}")
    public String productDetail(@PathVariable Integer productId,
                                @RequestParam(value = "color", required = false) String color,
                                @RequestParam(value = "size", required = false) String size,
                                Model model) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        var images = productImageService.getImagesForProduct(productId);
        String primaryImageUrl = images.isEmpty() ? null : images.get(0).getPublicUrl();
        var galleryUrls = images.stream().map(i -> i.getPublicUrl()).toList();

        List<String> colors = productVariantRepository.findDistinctActiveColorNamesByProductId(productId);
        List<String> sizes = (color != null && !color.isBlank())
                ? productVariantRepository.findDistinctActiveSizeNumbersByProductIdAndColorName(productId, color)
                : List.of();

        ProductVariant selectedVariant = null;
        if (color != null && !color.isBlank() && size != null && !size.isBlank()) {
            List<ProductVariant> matches = productVariantRepository.findActiveByProductIdAndColorNameAndSizeNumber(productId, color, size);
            if (!matches.isEmpty()) {
                selectedVariant = matches.get(0);
            }
        }

        var currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", cartDbService.getCartCount(currentUser));

        model.addAttribute("product", product);
        model.addAttribute("primaryImageUrl", primaryImageUrl);
        model.addAttribute("galleryImageUrls", galleryUrls);

        model.addAttribute("colors", colors);
        model.addAttribute("sizes", sizes);
        model.addAttribute("selectedColor", color);
        model.addAttribute("selectedSize", size);
        model.addAttribute("selectedVariant", selectedVariant);

        return "customer/product_detail";
    }
}
