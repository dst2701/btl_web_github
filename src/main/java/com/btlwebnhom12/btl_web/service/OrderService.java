package com.btlwebnhom12.btl_web.service;

import com.btlwebnhom12.btl_web.dto.CartItemView;
import com.btlwebnhom12.btl_web.entity.*;
import com.btlwebnhom12.btl_web.repository.CartItemRepository;
import com.btlwebnhom12.btl_web.repository.CartRepository;
import com.btlwebnhom12.btl_web.repository.OrderItemRepository;
import com.btlwebnhom12.btl_web.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductImageService productImageService;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        CartRepository cartRepository,
                        CartItemRepository cartItemRepository,
                        ProductImageService productImageService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productImageService = productImageService;
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersForUser(User user) {
        if (user == null || user.getId() == null) {
            return List.of();
        }
        return orderRepository.findAllByUser_IdOrderByIdDesc(user.getId());
    }

    @Transactional(readOnly = true)
    public Order getOrderOrThrow(Integer orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }

    @Transactional(readOnly = true)
    public List<OrderItem> getOrderItems(Integer orderId) {
        return orderItemRepository.findAllByOrderIdWithVariant(orderId);
    }

    /**
     * Create a new order from selected cart variant IDs.
     * Also removes purchased items from the active cart.
     */
    @Transactional
    public Integer checkoutSelected(User user, Collection<Integer> variantIds) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("User is required");
        }
        if (variantIds == null || variantIds.isEmpty()) {
            throw new IllegalArgumentException("Please select at least 1 item");
        }

        Cart cart = cartRepository.findByUser_IdAndStatus(user.getId(), Cart.Status.active)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        // Load all items in cart with product/variant details, then filter by selected IDs
        List<CartItem> cartItems = cartItemRepository.findAllByCartIdWithVariant(cart.getId());
        Map<Integer, CartItem> byVariant = new HashMap<>();
        for (CartItem ci : cartItems) {
            if (ci.getVariant() != null && ci.getVariant().getId() != null) {
                byVariant.put(ci.getVariant().getId(), ci);
            }
        }

        List<CartItem> selectedItems = new ArrayList<>();
        for (Integer id : variantIds) {
            CartItem ci = byVariant.get(id);
            if (ci != null) {
                selectedItems.add(ci);
            }
        }

        if (selectedItems.isEmpty()) {
            throw new IllegalArgumentException("Selected items are not in your cart");
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(Order.Status.pending);
        order.setCustomerName(user.getFullName() != null ? user.getFullName() : user.getUsername());
        order.setPhoneNumber(user.getPhone());
        order.setShippingAddress(null);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : selectedItems) {
            BigDecimal unit = ci.getUnitPrice() != null ? ci.getUnitPrice() : BigDecimal.ZERO;
            int qty = ci.getQuantity() != null ? ci.getQuantity() : 0;
            total = total.add(unit.multiply(BigDecimal.valueOf(qty)));
        }
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);

        for (CartItem ci : selectedItems) {
            OrderItem oi = new OrderItem();
            oi.setOrder(saved);
            oi.setVariant(ci.getVariant());
            oi.setQuantity(ci.getQuantity() != null ? ci.getQuantity() : 0);
            oi.setUnitPrice(ci.getUnitPrice() != null ? ci.getUnitPrice() : BigDecimal.ZERO);
            oi.setSubtotal(oi.getUnitPrice().multiply(BigDecimal.valueOf(oi.getQuantity())));
            orderItemRepository.save(oi);
        }

        // Remove purchased items from cart
        for (CartItem ci : selectedItems) {
            cartItemRepository.delete(ci);
        }

        return saved.getId();
    }

    @Transactional(readOnly = true)
    public List<CartItemView> toViews(List<OrderItem> orderItems) {
        List<CartItemView> views = new ArrayList<>();

        var productIds = orderItems.stream()
                .map(oi -> oi.getVariant() != null && oi.getVariant().getProduct() != null ? oi.getVariant().getProduct().getId() : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        var primaryByProductId = productImageService.getPrimaryImageUrls(productIds);

        for (OrderItem oi : orderItems) {
            ProductVariant v = oi.getVariant();
            if (v == null || v.getProduct() == null) continue;

            CartItemView view = new CartItemView();
            view.setVariantId(v.getId());
            view.setProductId(v.getProduct().getId());
            view.setName(v.getProduct().getName());
            view.setImageUrl(primaryByProductId.get(v.getProduct().getId()));
            if (v.getColor() != null) view.setColor(v.getColor().getColorName());
            if (v.getSize() != null) view.setSize(v.getSize().getSizeNumber());
            view.setUnitPrice(oi.getUnitPrice());
            view.setQuantity(oi.getQuantity());
            views.add(view);
        }
        return views;
    }
}
