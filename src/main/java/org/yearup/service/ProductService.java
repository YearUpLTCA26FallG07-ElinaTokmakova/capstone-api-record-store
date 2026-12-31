package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.product.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> search(Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice, String subCategory) {
        List<Product> products = categoryId != null
                ? productRepository.findByCategoryId(categoryId)
                : productRepository.findAll();

        return products.stream()
                .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .filter(p -> subCategory == null || subCategory.equalsIgnoreCase(p.getSubCategory()))
//                .filter(Product::isFeatured)
                .toList();
    }

    public List<Product> listByCategoryId(int categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    public Product getById(int productId) {
        return productRepository.findById(productId).orElse(null);
    }

    public Product create(Product product) {
        product.setProductId(0);

        validateProductFields(product);

        return productRepository.save(product);
    }

    public Product update(int productId, Product product) {
        Product existing = productRepository.findById(productId).orElseThrow();

        validateProductFields(product);

        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        existing.setCategoryId(product.getCategoryId());
        existing.setDescription(product.getDescription());
        existing.setSubCategory(product.getSubCategory());
        existing.setStock(product.getStock());
        existing.setFeatured(product.isFeatured());
        existing.setImageUrl(product.getImageUrl());

        return productRepository.save(existing);
    }

    public void delete(int productId) {
        productRepository.deleteById(productId);
    }

    /**
     * Helper method: Validates product fields for creating and updating
     */
    public void validateProductFields(Product product) {
        // Check name
        if (product.getName() == null
                || product.getName().isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }

        // Check price
        if (product.getPrice() == null
                || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Product price must be greater than 0.");
        }

        // Check categoryId
        if (product.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Product category id must be greater than 0.");
        }

        // Check description
        if (product.getDescription() == null
                || product.getDescription().isBlank()) {
            throw new IllegalArgumentException("Product description cannot be empty.");
        }

        // Check subCategory
        if (product.getSubCategory() == null
                || product.getSubCategory().isBlank()) {
            throw new IllegalArgumentException("Product subcategory cannot be empty.");
        }

        // Check stock
        if (product.getStock() < 0) {
            throw new IllegalArgumentException("Product stock cannot be negative.");
        }

        // Check imageUrl
        if (product.getImageUrl() == null
                || product.getImageUrl().isBlank()) {
            throw new IllegalArgumentException("Product imageUrl cannot be empty.");
        }
    }
}
