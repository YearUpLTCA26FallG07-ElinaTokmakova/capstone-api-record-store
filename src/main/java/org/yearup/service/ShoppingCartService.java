package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ShoppingCartService {
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    /**
     * Load current user's cart items, look up each product, and build the ShoppingCart
     *
     * @param userId cart owner
     * @return built cart for current user, empty or with already added items
     */
    public ShoppingCart getByUserId(int userId) {

        // Get all cart items for current user
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);

        // Create cart
        ShoppingCart cart = new ShoppingCart();

        for (CartItem item : cartItems) {

            // Get product
            int productId = item.getProductId();
            Product product = productService.getById(productId);
            if (product == null) {
                continue;
            }

            // Create shopping cart item with product and quantity
            ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
            shoppingCartItem.setProduct(product);
            shoppingCartItem.setQuantity(item.getQuantity());

            // Add shopping cart item to cart
            cart.add(shoppingCartItem);
        }

        return cart;
    }

    /**
     * Add a product to the user's cart. Increase count by 1 if already  in the cart
     *
     * @param userId cart owner
     * @param productId id of the product to add
     * @return updated cart
     */
    public ShoppingCart addProductToCart(int userId, int productId) {

        if (productService.getById(productId) == null) {
            throw new NoSuchElementException("Product not found.");
        }

        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // If product is already in cart
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + 1);

            shoppingCartRepository.save(existing);
        } else {
            CartItem added = new CartItem();
            added.setUserId(userId);
            added.setProductId(productId);
            added.setQuantity(1);

            shoppingCartRepository.save(added);
        }

        return getByUserId(userId);
    }

    /**
     * Update the quantity of a product that is already in the cart
     *
     * @param userId cart owner
     * @param productId id of the product to update in cart
     * @param quantity cart item quantity will be changed to this number
     * @return updated cart
     */
    public ShoppingCart updateCartItemQuantity(int userId, int productId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }

        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (existing == null) {
            throw new NoSuchElementException("Product not in cart.");
        }

        existing.setQuantity(quantity);
        shoppingCartRepository.save(existing);

        return getByUserId(userId);
    }

    /**
     * Delete all items in cart
     *
     * @param userId cart owner
     */
    @Transactional
    public void clearCart(int userId) {
        shoppingCartRepository.deleteByUserId(userId);
    }
}
