package com.onmarket.controller;

import com.onmarket.dto.ApiResponse;
import com.onmarket.entity.CartItem;
import com.onmarket.entity.Order;
import com.onmarket.entity.OrderItem;
import com.onmarket.entity.User;
import com.onmarket.repository.CartItemRepository;
import com.onmarket.repository.OrderRepository;
import com.onmarket.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;

    public OrderController(OrderRepository orderRepository,
                          CartItemRepository cartItemRepository,
                          UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    @Transactional
    public ApiResponse<Order> createOrder(@RequestParam String shippingAddress,
                                           @RequestParam String phone,
                                           Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ApiResponse.error("用户不存在");
        }

        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        if (cartItems.isEmpty()) {
            return ApiResponse.error("购物车为空");
        }

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setShippingAddress(shippingAddress);
        order.setPhone(phone);
        order.setStatus(Order.OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getProduct().getPrice());
            orderItem.setProductName(cartItem.getProduct().getName());
            order.addOrderItem(orderItem);

            BigDecimal itemTotal = cartItem.getProduct().getPrice()
                .multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }
        order.setTotalAmount(totalAmount);

        order = orderRepository.save(order);
        cartItemRepository.deleteByUser(user);

        return ApiResponse.success("订单创建成功", order);
    }

    @GetMapping
    public ApiResponse<Page<Order>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ApiResponse.error("用户不存在");
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders = orderRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        return ApiResponse.success(orders);
    }

    @GetMapping("/{id}")
    public ApiResponse<Order> getOrderById(@PathVariable Long id,
                                            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return ApiResponse.error("订单不存在");
        }
        Order order = orderOpt.get();
        if (!order.getUser().getId().equals(userId)) {
            return ApiResponse.error("无权查看此订单");
        }
        return ApiResponse.success(order);
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<Order> cancelOrder(@PathVariable Long id,
                                           Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return ApiResponse.error("订单不存在");
        }
        Order order = orderOpt.get();
        if (!order.getUser().getId().equals(userId)) {
            return ApiResponse.error("无权取消此订单");
        }
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            return ApiResponse.error("订单状态不允许取消");
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        return ApiResponse.success("订单已取消", orderRepository.save(order));
    }

    private String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "OM" + timestamp + uuid;
    }
}
