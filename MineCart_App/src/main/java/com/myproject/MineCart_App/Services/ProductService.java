package com.myproject.MineCart_App.Services;

import com.myproject.MineCart_App.Entities.Category;
import com.myproject.MineCart_App.Entities.Product;
import com.myproject.MineCart_App.Entities.ProductImage;
import com.myproject.MineCart_App.Repositories.CategoryRepository;
import com.myproject.MineCart_App.Repositories.ProductImageRepository;
import com.myproject.MineCart_App.Repositories.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    // Fetch products by category
    public List<Product> getProductsByCategory(String categoryName) {

        if (categoryName != null && !categoryName.isEmpty()) {

            Optional<Category> categoryOpt = categoryRepository.findByCategoryName(categoryName);

            if (categoryOpt.isPresent()) {
                Category category = categoryOpt.get();
                return productRepository.findByCategory_CategoryId(category.getCategoryId());
            }

            throw new RuntimeException("Category not found");
        }

        return productRepository.findAll();
    }

    // Fetch product image URLs
    public List<String> getProductImages(Integer productId) {

        List<ProductImage> productImages =
                productImageRepository.findByProduct_ProductId(productId);

        List<String> imageUrls = new ArrayList<>();

        for (ProductImage image : productImages) {
            imageUrls.add(image.getImageUrl());
        }

        return imageUrls;
    }
}