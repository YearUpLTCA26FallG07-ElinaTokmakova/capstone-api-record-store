package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.cart.ShoppingCart;
import org.yearup.models.order.Order;
import org.yearup.models.user.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("orders")
@CrossOrigin
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    /**
     * Get all orders for current user
     *
     * @param principal currently logged-in user
     * @return all orders for current user or empty list (200 OK)
     */
    @GetMapping
    public List<Order> getOrdersByUserId(Principal principal) {
        int userId = getCurrentUserId(principal);

        return orderService.getOrdersByUserId(userId);
    }

    /**
     * Create new order from current shopping cart
     *
     * @param principal currently logged-in user
     * @return order body and 201 Created
     */
    @PostMapping
    public ResponseEntity<Order> create(Principal principal) {

        int userId = getCurrentUserId(principal);

        try {
            Order order = orderService.checkout(userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    /**
     * Helper method: Get user id for currently logged-in user
     *
     * @param principal currently logged-in user
     * @return userId used for finding cart in database
     * @throws ResponseStatusException 401 Unauthorized if not logged-in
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
