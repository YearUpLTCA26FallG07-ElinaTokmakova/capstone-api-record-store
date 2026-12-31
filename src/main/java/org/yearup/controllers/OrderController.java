package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.order.Order;
import org.yearup.models.user.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.List;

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
     * Converts the current user's shopping cart into a new order.
     * Creates a record in the orders table and one order line item per cart item, then clears the cart.
     * No request body required.
     */
//    @PostMapping
//
//    public Order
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
