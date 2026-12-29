package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    /**
     * Loads current user's cart rows, looks up each product, and build the ShoppingCart
     * @return built cart for current user, with all items added
     */
    public ShoppingCart getByUserId(int userId)
    {
        // Get all cart items for current user
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);

        // Create cart
        ShoppingCart cart = new ShoppingCart();

         for (CartItem item : cartItems) {

             // Get product
             int productId = item.getProductId();
             Product product = productService.getById(productId);

             // Create shopping cart item with product and quantity
             ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
             shoppingCartItem.setProduct(product);
             shoppingCartItem.setQuantity(item.getQuantity());

             // Add shopping cart item to cart
             cart.add(shoppingCartItem);
         }

         return cart;
    }

    // add additional methods here
    public ShoppingCart addProductToCart(int productId) {
        return null;
    }
}
