package com.myproject.MineCart_App.Services;

import com.myproject.MineCart_App.Entities.CartItem;
import com.myproject.MineCart_App.Entities.Product;
import com.myproject.MineCart_App.Entities.ProductImage;
import com.myproject.MineCart_App.Entities.User;
import com.myproject.MineCart_App.Repositories.CartRepository;
import com.myproject.MineCart_App.Repositories.ProductImageRepository;
import com.myproject.MineCart_App.Repositories.ProductRepository;
import com.myproject.MineCart_App.Repositories.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    // ✅ Get Cart Items for a User
    public Map<String, Object> getCartItems(int userId) {

        List<CartItem> cartItems =
                cartRepository.findCartItemsWithProductDetails(userId);

        Map<String, Object> response = new HashMap<>();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        response.put("username", user.getUsername());
        response.put("role", user.getRole().toString());

        List<Map<String, Object>> products = new ArrayList<>();
        double overallTotalPrice = 0;

        for (CartItem cartItem : cartItems) {

            Map<String, Object> productDetails = new HashMap<>();

            Product product = cartItem.getProduct();

            List<ProductImage> productImages =
                    productImageRepository.findByProduct_ProductId(product.getProductId());

            String imageUrl = (productImages != null && !productImages.isEmpty())
                    ? productImages.get(0).getImageUrl()
                    : "default-image-url";

            productDetails.put("product_id", product.getProductId());
            productDetails.put("image_url", imageUrl);
            productDetails.put("name", product.getName());
            productDetails.put("description", product.getDescription());
            productDetails.put("price_per_unit", product.getPrice());
            productDetails.put("quantity", cartItem.getQuantity());
            productDetails.put("total_price",
                    cartItem.getQuantity() * product.getPrice().doubleValue());

            products.add(productDetails);

            overallTotalPrice +=
                    cartItem.getQuantity() * product.getPrice().doubleValue();
        }

        Map<String, Object> cart = new HashMap<>();
        cart.put("products", products);
        cart.put("overall_total_price", overallTotalPrice);

        response.put("cart", cart);

        return response;
    }

    // ✅ Optimized Cart Count
    public int getCartCount(int userId) {

        return cartRepository.countTotalItems(userId);
    }

    // ✅ Add to Cart
    public void addToCart(int userId, int productId, int quantity) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        Optional<CartItem> existingItem =
                cartRepository.findByUserAndProducts(userId, productId);

        if (existingItem.isPresent()) {

            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartRepository.save(item);

        } else {

            CartItem newItem = new CartItem(user, product, quantity);
            cartRepository.save(newItem);
        }
    }

    public void updateCartItemQuantity(int userId, int productId, int quantity) {

        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        Optional<CartItem> existingItem =
                cartRepository.findByUserAndProducts(userId, productId);

        if (existingItem.isPresent()) {

            CartItem cartItem = existingItem.get();

            if (quantity == 0) {
                cartRepository.deleteCartItem(userId, productId);
            } else {
                cartItem.setQuantity(quantity);
                cartRepository.save(cartItem);
            }
        }
    }

    public void deleteCartItem(int userId, int productId) {

        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        cartRepository.deleteCartItem(userId, productId);
    }
}