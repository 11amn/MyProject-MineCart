package com.myproject.MineCart_App.Repositories;

import com.myproject.MineCart_App.Entities.CartItem;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface CartRepository extends JpaRepository<CartItem, Integer> {

    // Fetch cart item for a given userId and productId
    @Query("SELECT c FROM CartItem c WHERE c.user.userId = :userId AND c.product.productId = :productId")
    Optional<CartItem> findByUserAndProducts(@Param("userId") int userId,
                                             @Param("productId") int productId);


    // Fetch cart items with product and image details
    @Query("SELECT c FROM CartItem c " +
            "JOIN FETCH c.product p " +
            "LEFT JOIN FETCH ProductImage pi ON p.productId = pi.product.productId " +
            "WHERE c.user.userId = :userId")
    List<CartItem> findCartItemsWithProductDetails(@Param("userId") int userId);


    // Update quantity for a specific cart item
    @Modifying
    @Transactional
    @Query("UPDATE CartItem c SET c.quantity = :quantity WHERE c.id = :cartItemId")
    void updateCartItemQuantity(@Param("cartItemId") int cartItemId,
                                @Param("quantity") int quantity);


    // Delete a product from the cart
    @Modifying
    @Transactional
    @Query("DELETE FROM CartItem c WHERE c.user.userId = :userId AND c.product.productId = :productId")
    void deleteCartItem(@Param("userId") int userId,
                        @Param("productId") int productId);


    // Count total items in cart
    @Query("SELECT COALESCE(SUM(c.quantity), 0) FROM CartItem c WHERE c.user.userId = :userId")
    int countTotalItems(@Param("userId") int userId);


    // Delete all cart items for a user
    @Modifying
    @Transactional
    @Query("DELETE FROM CartItem c WHERE c.user.userId = :userId")
    void deleteAllCartItemsByUserId(@Param("userId") int userId);

}