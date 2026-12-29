package org.yearup.controllers;

import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("cart")
@CrossOrigin
public class ShoppingCartController {
    // a shopping cart controller depends on the service layer
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    /**
     * Get the current user's shopping cart
     *
     * @param principal currently logged-in user
     * @return user's cart
     */
    @GetMapping
    public ShoppingCart getCart(Principal principal) {
        int userId = getCurrentUserId(principal);
        return shoppingCartService.getByUserId(userId);
    }

    /**
     * Add a product to the current user's cart. Increase quantity by 1 if a product is already in the cart.
     *
     * @param principal currently logged-in user
     * @param productId product id to add to cart from url
     * @return updated cart (201 Created)
     */
    @PostMapping("/products/{productId}")
    public ResponseEntity<ShoppingCart> addProductToCart(Principal principal,
                                                         @PathVariable int productId) {
        int userId = getCurrentUserId(principal);

        try {
            ShoppingCart cart = shoppingCartService.addProductToCart(userId, productId);
            return ResponseEntity.status(HttpStatus.CREATED).body(cart);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    /**
     * Update quantity of a product that is already in the cart
     *
     * @param principal currently logged-in user
     * @param productId product id to update in cart from url
     * @param item request body, only quantity
     * @return updated cart (200 OK)
     */
    // add a PUT method to update an existing product in the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be updated)
    // the BODY should be a ShoppingCartItem - quantity is the only value that will be updated; return the cart (200 OK)
    @PutMapping("/products/{productId}")
    public ResponseEntity<ShoppingCart> updateProductQuantity(Principal principal,
                                                              @PathVariable int productId,
                                                              @RequestBody ShoppingCartItem item) {
        int userId = getCurrentUserId(principal);

        try {
            int quantity = item.getQuantity();
            ShoppingCart cart = shoppingCartService.updateCartItemQuantity(userId, productId, quantity);

            return ResponseEntity.ok(cart);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    /**
     * Clear all products from the current user's cart
     *
     * @param principal currently logged-in user
     * @return empty shopping cart (200 OK)
     */
    @DeleteMapping
    public ResponseEntity<ShoppingCart> deleteCart(Principal principal) {

        int userId = getCurrentUserId(principal);
        shoppingCartService.clearCart(userId);
        ShoppingCart cart = shoppingCartService.getByUserId(userId);

        return ResponseEntity.ok(cart);
    }

    /**
     * Helper method: Get user id for currently logged-in user
     *
     * @param principal currently logged-in user
     * @return userId used for finding cart in database
     */
    private int getCurrentUserId(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // get the currently logged-in username
        String userName = principal.getName();

        // find database user by username
        User user = userService.getByUserName(userName);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return user.getId();
    }
}
