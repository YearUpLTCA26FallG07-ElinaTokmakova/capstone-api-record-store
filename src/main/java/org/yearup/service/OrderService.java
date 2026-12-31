package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.cart.ShoppingCart;
import org.yearup.models.cart.ShoppingCartItem;
import org.yearup.models.order.Order;
import org.yearup.models.order.OrderLineItem;
import org.yearup.models.user.Profile;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.ShoppingCartRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrderService {

    private final OrderRepository orderRepository; // find and save orders
    private final ShoppingCartService shoppingCartService; // get cart items and clear cart
    private final OrderLineItemRepository orderLineItemRepository; // save cart items here
    private final ProfileService profileService; // get address

    public OrderService(OrderRepository orderRepository, ShoppingCartService shoppingCartService, OrderLineItemRepository orderLineItemRepository, ProfileService profileService) {
        this.orderRepository = orderRepository;
        this.shoppingCartService = shoppingCartService;
        this.orderLineItemRepository = orderLineItemRepository;
        this.profileService = profileService;
    }

    /**
     * Find all order for current user
     *
     * @param userId received from controller
     * @return list of all orders or empty list (200 OK)
     */
    public List<Order> getOrdersByUserId(int userId) {
        return orderRepository.findByUserId(userId);
    }

    /**
     * Converts the current user's shopping cart into a new order.
     * Creates a record in the orders table and one order line item per cart item, then clears the cart.
     *
     * @param userId currently logged-in user
     * @return created order
     */
    @Transactional
    public Order checkout(int userId) {

        ShoppingCart cart = shoppingCartService.getByUserId(userId);
        // Do not check out if no items in cart
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot checkout when no items added.");
        }
        // Do not check out if profile not found
        Profile profile = profileService.getByUserId(userId);
        if (profile == null) {
            throw new NoSuchElementException("Profile not found");
        }

        // Create order and set values
        Order order = new Order();

        order.setUserId(userId);

        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());

        BigDecimal subtotal = cart.getTotal();
        order.setShippingAmount(order.checkForFreeShipping(subtotal));

        LocalDateTime date = LocalDateTime.now();
        order.setDate(date);

        Order saved = orderRepository.save(order);

        // Create order line items
        for (ShoppingCartItem item : cart.getItems().values()) {
            OrderLineItem orderLineItem = new OrderLineItem();

            orderLineItem.setOrderId(saved.getOrderId());
            orderLineItem.setProductId(item.getProductId());
            orderLineItem.setSalesPrice(item.getProductPrice());
            orderLineItem.setQuantity(item.getQuantity());

            orderLineItemRepository.save(orderLineItem);
        }

        shoppingCartService.clearCart(userId);

        return saved;
    }

}
