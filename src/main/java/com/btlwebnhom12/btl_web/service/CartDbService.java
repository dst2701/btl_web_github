package com.btlwebnhom12.btl_web.service;

import com.btlwebnhom12.btl_web.dto.CartItemView;
import com.btlwebnhom12.btl_web.entity.*;
import com.btlwebnhom12.btl_web.repository.CartItemRepository;
import com.btlwebnhom12.btl_web.repository.CartRepository;
import com.btlwebnhom12.btl_web.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartDbService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageService productImageService;

    public CartDbService(CartRepository cartRepository,
                         CartItemRepository cartItemRepository,
                         ProductVariantRepository productVariantRepository,
                         ProductImageService productImageService) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productVariantRepository = productVariantRepository;
        this.productImageService = productImageService;
    }

    @Transactional
    public Cart getOrCreateActiveCart(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("User is required for cart");
        }

        return cartRepository.findByUser_IdAndStatus(user.getId(), Cart.Status.active)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    cart.setStatus(Cart.Status.active);
                    return cartRepository.save(cart);
                });
    }

    @Transactional
    public void addVariant(User user, Integer variantId, int qty) {
        int safeQty = Math.max(1, qty);
        Cart cart = getOrCreateActiveCart(user);

        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Variant not found: " + variantId));

        CartItem item = cartItemRepository.findByCart_IdAndVariant_Id(cart.getId(), variantId)
                .orElseGet(() -> {
                    CartItem ci = new CartItem();
                    ci.setCart(cart);
                    ci.setVariant(variant);
                    ci.setQuantity(0);
                    ci.setUnitPrice(resolveUnitPrice(variant));
                    return ci;
                });

        int current = item.getQuantity() != null ? item.getQuantity() : 0;
        item.setQuantity(current + safeQty);
        item.setUnitPrice(resolveUnitPrice(variant));

        cartItemRepository.save(item);
    }

    private BigDecimal resolveUnitPrice(ProductVariant variant) {
        if (variant == null) {
            return BigDecimal.ZERO;
        }
        Product product = variant.getProduct();
        if (product != null && product.getBasePrice() != null) {
            return product.getBasePrice();
        }
        return BigDecimal.ZERO;
    }

    @Transactional
    public void updateQuantityByVariant(User user, Integer variantId, int qty) {
        Cart cart = getOrCreateActiveCart(user);

        CartItem item = cartItemRepository.findByCart_IdAndVariant_Id(cart.getId(), variantId)
                .orElse(null);

        if (item == null) {
            return;
        }

        if (qty <= 0) {
            cartItemRepository.delete(item);
            return;
        }

        item.setQuantity(qty);
        cartItemRepository.save(item);
    }

    @Transactional
    public void removeVariant(User user, Integer variantId) {
        Cart cart = getOrCreateActiveCart(user);
        cartItemRepository.findByCart_IdAndVariant_Id(cart.getId(), variantId)
                .ifPresent(cartItemRepository::delete);
    }

    @Transactional(readOnly = true)
    public int getCartCount(User user) {
        if (user == null || user.getId() == null) {
            return 0;
        }
        Cart cart = cartRepository.findByUser_IdAndStatus(user.getId(), Cart.Status.active)
                .orElse(null);
        if (cart == null) {
            return 0;
        }
        return cartItemRepository.sumQuantityByCartId(cart.getId());
    }

    @Transactional(readOnly = true)
    public List<CartItemView> getItems(User user) {
        if (user == null || user.getId() == null) {
            return List.of();
        }

        Cart cart = cartRepository.findByUser_IdAndStatus(user.getId(), Cart.Status.active)
                .orElse(null);

        if (cart == null) {
            return List.of();
        }

        List<CartItem> cartItems = cartItemRepository.findAllByCartIdWithVariant(cart.getId());
        List<CartItemView> items = new ArrayList<>();

        var productIds = cartItems.stream()
                .map(ci -> ci.getVariant() != null && ci.getVariant().getProduct() != null ? ci.getVariant().getProduct().getId() : null)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        var primaryByProductId = productImageService.getPrimaryImageUrls(productIds);

        for (CartItem ci : cartItems) {
            ProductVariant vnt = ci.getVariant();
            if (vnt == null) {
                continue;
            }
            Product p = vnt.getProduct();
            if (p == null) {
                continue;
            }

            CartItemView v = new CartItemView();
            v.setVariantId(vnt.getId());
            v.setProductId(p.getId());
            v.setName(p.getName());
            v.setImageUrl(primaryByProductId.get(p.getId()));

            if (vnt.getColor() != null) {
                v.setColor(vnt.getColor().getColorName());
            }
            if (vnt.getSize() != null) {
                v.setSize(vnt.getSize().getSizeNumber());
            }

            v.setUnitPrice(ci.getUnitPrice() != null ? ci.getUnitPrice() : BigDecimal.ZERO);
            v.setQuantity(ci.getQuantity() != null ? ci.getQuantity() : 0);
            items.add(v);
        }

        return items;
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalAmount(User user) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItemView item : getItems(user)) {
            total = total.add(item.getLineTotal());
        }
        return total;
    }
}
