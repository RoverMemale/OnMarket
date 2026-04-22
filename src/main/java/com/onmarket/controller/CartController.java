package com.onmarket.controller;

import com.onmarket.dto.ApiResponse;
import com.onmarket.entity.CartItem;
import com.onmarket.entity.Product;
import com.onmarket.entity.User;
import com.onmarket.repository.CartItemRepository;
import com.onmarket.repository.ProductRepository;
import com.onmarket.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartController(CartItemRepository cartItemRepository, 
                         ProductRepository productRepository,
                         UserRepository userRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ApiResponse<List<CartItem>> getCart(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ApiResponse.error("用户不存在");
        }
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        return ApiResponse.success(cartItems);
    }

    @PostMapping
    public ApiResponse<CartItem> addToCart(@RequestParam Long productId,
                                            @RequestParam(defaultValue = "1") Integer quantity,
                                            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElse(null);
        Product product = productRepository.findById(productId).orElse(null);

        if (user == null) {
            return ApiResponse.error("用户不存在");
        }
        if (product == null || !product.getActive()) {
            return ApiResponse.error("产品不存在");
        }

        Optional<CartItem> existingCartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if (existingCartItem.isPresent()) {
            CartItem cartItem = existingCartItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            return ApiResponse.success(cartItemRepository.save(cartItem));
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setUser(user);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            return ApiResponse.success(cartItemRepository.save(cartItem));
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<CartItem> updateCartItem(@PathVariable Long id,
                                                 @RequestParam Integer quantity,
                                                 Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Optional<CartItem> cartItemOpt = cartItemRepository.findById(id);
        if (cartItemOpt.isEmpty()) {
            return ApiResponse.error("购物车项不存在");
        }
        CartItem cartItem = cartItemOpt.get();
        if (!cartItem.getUser().getId().equals(userId)) {
            return ApiResponse.error("无权操作此购物车项");
        }
        cartItem.setQuantity(quantity);
        return ApiResponse.success(cartItemRepository.save(cartItem));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> removeFromCart(@PathVariable Long id,
                                             Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Optional<CartItem> cartItemOpt = cartItemRepository.findById(id);
        if (cartItemOpt.isEmpty()) {
            return ApiResponse.error("购物车项不存在");
        }
        CartItem cartItem = cartItemOpt.get();
        if (!cartItem.getUser().getId().equals(userId)) {
            return ApiResponse.error("无权操作此购物车项");
        }
        cartItemRepository.delete(cartItem);
        return ApiResponse.success("删除成功", null);
    }

    @DeleteMapping
    @Transactional
    public ApiResponse<Void> clearCart(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ApiResponse.error("用户不存在");
        }
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        cartItemRepository.deleteAll(cartItems);
        return ApiResponse.success("清空成功", null);
    }
}
