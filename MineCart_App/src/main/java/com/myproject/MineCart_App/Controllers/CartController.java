package com.myproject.MineCart_App.Controllers;

import com.myproject.MineCart_App.Entities.User;
import com.myproject.MineCart_App.Repositories.UserRepository;
import com.myproject.MineCart_App.Services.CartService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserRepository userRepository;

    // ✅ Fetch all cart items
    @GetMapping("/items")
    public ResponseEntity<Map<String, Object>> getCartItems(HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");

        Map<String, Object> cartItems = cartService.getCartItems(user.getUserId());

        return ResponseEntity.ok(cartItems);
    }

    // ✅ Cart Count
    @GetMapping("/count")
    public ResponseEntity<Map<String, Integer>> getCartCount(HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");

        int count = cartService.getCartCount(user.getUserId());

        return ResponseEntity.ok(Map.of("count", count));
    }

    // ✅ Update quantity
    @PutMapping("/update")
    public ResponseEntity<Void> updateCartItemQuantity(@RequestBody Map<String, Object> request) {

        String username = (String) request.get("username");
        int productId = (int) request.get("productId");
        int quantity = (int) request.get("quantity");

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found with username: " + username));

        cartService.updateCartItemQuantity(user.getUserId(), productId, quantity);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    // ✅ FIXED DELETE ITEM (now uses authenticated user)
    @DeleteMapping("/delete")
    public ResponseEntity<Void> deleteCartItem(@RequestBody Map<String, Object> request,
                                               HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute("authenticatedUser");

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        int productId = (int) request.get("productId");

        cartService.deleteCartItem(user.getUserId(), productId);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    // ✅ Add to cart
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Object> request,
                                       HttpServletRequest httpRequest) {

        try {

            User user = (User) httpRequest.getAttribute("authenticatedUser");

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Unauthorized"));
            }

            int productId = (int) request.get("productId");
            int quantity = (int) request.getOrDefault("quantity", 1);

            cartService.addToCart(user.getUserId(), productId, quantity);

            return ResponseEntity.ok(Map.of("message", "Product added to cart"));

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}