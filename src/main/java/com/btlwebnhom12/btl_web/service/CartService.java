package com.btlwebnhom12.btl_web.service;

import com.btlwebnhom12.btl_web.dto.CartItemView;
import com.btlwebnhom12.btl_web.entity.ProductVariant;
import com.btlwebnhom12.btl_web.entity.User;
import com.btlwebnhom12.btl_web.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * @deprecated Replaced by {@link CartDbService}. Kept temporarily to avoid breaking autowiring in older code.
 */
@Deprecated
@Service
public class CartService {

    private final CartDbService cartDbService;
    private final UserService userService;
    private final ProductVariantRepository productVariantRepository;

    public CartService(CartDbService cartDbService, UserService userService, ProductVariantRepository productVariantRepository) {
        this.cartDbService = cartDbService;
        this.userService = userService;
        this.productVariantRepository = productVariantRepository;
    }

    /**
     * Legacy compatibility: pick the first active variant for the product.
     * New UI should always go through product detail to select a variant.
     */
    public void addProduct(Object ignoredSession, Integer productId, int qty) {
        User user = userService.getCurrentUser();
        Integer variantId = resolveDefaultVariantId(productId);
        cartDbService.addVariant(user, variantId, qty);
    }

    public void updateQuantity(Object ignoredSession, Integer productId, int qty) {
        User user = userService.getCurrentUser();
        Integer variantId = resolveDefaultVariantId(productId);
        cartDbService.updateQuantityByVariant(user, variantId, qty);
    }

    public void removeProduct(Object ignoredSession, Integer productId) {
        User user = userService.getCurrentUser();
        Integer variantId = resolveDefaultVariantId(productId);
        cartDbService.removeVariant(user, variantId);
    }

    public int getCartCount(Object ignoredSession) {
        User user = userService.getCurrentUser();
        return cartDbService.getCartCount(user);
    }

    public List<CartItemView> getItems(Object ignoredSession) {
        User user = userService.getCurrentUser();
        return cartDbService.getItems(user);
    }

    public BigDecimal getTotalAmount(Object ignoredSession) {
        User user = userService.getCurrentUser();
        return cartDbService.getTotalAmount(user);
    }

    private Integer resolveDefaultVariantId(Integer productId) {
        if (productId == null) {
            throw new IllegalArgumentException("productId is required");
        }
        List<ProductVariant> variants = productVariantRepository.findActiveByProductIdWithColorSize(productId);
        if (variants.isEmpty()) {
            throw new IllegalStateException("Product has no active variants: " + productId);
        }
        return variants.get(0).getId();
    }
}
