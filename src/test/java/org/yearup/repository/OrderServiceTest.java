package org.yearup.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.cart.ShoppingCart;
import org.yearup.models.cart.ShoppingCartItem;
import org.yearup.models.order.Order;
import org.yearup.models.order.OrderLineItem;
import org.yearup.models.product.Product;
import org.yearup.models.user.Profile;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;
import org.yearup.service.OrderService;
import org.yearup.service.ProfileService;
import org.yearup.service.ShoppingCartService;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ShoppingCartService shoppingCartService;

    @Mock
    private OrderLineItemRepository orderLineItemRepository;

    @Mock
    private ProfileService profileService;

    @InjectMocks
    private OrderService orderService;

    private Product product(int id, String price) {
        return new Product(id, "Product " + id, new BigDecimal(price), 1,
                "desc", "Rock", 50, false, "img.jpg");
    }

    private ShoppingCartItem cartItem(Product product, int quantity) {
        ShoppingCartItem item = new ShoppingCartItem();
        item.setProduct(product);
        item.setQuantity(quantity);
        return item;
    }

    private Profile profile() {
        Profile profile = new Profile();
        profile.setUserId(1);
        profile.setFirstName("Joe");
        profile.setLastName("Joesephus");
        profile.setPhone("800-555-1234");
        profile.setEmail("joejoesephus@email.com");
        profile.setAddress("789 Oak Avenue");
        profile.setCity("Dallas");
        profile.setState("TX");
        profile.setZip("75051");
        return profile;
    }

    /**
     * Stubs save() to return a separate instance carrying the generated id,
     * so tests prove checkout uses the saved order's id, not the unsaved object's.
     */
    private Order stubSavedOrder() {
        Order saved = new Order();
        saved.setOrderId(42);
        saved.setUserId(1);
        when(orderRepository.save(any(Order.class))).thenReturn(saved);
        return saved;
    }

    private OrderLineItem lineItemFor(List<OrderLineItem> lines, int productId) {
        return lines.stream()
                .filter(line -> line.getProductId() == productId)
                .findFirst()
                .orElseThrow(() -> new AssertionError("No line item for product " + productId));
    }

    @Test
    void checkout_createsOrderAndLineItemsCopiesProfileAddressAndClearsCart() {
        ShoppingCart cart = new ShoppingCart();
        cart.add(cartItem(product(1, "29.99"), 2));
        cart.add(cartItem(product(2, "15.00"), 1));

        when(shoppingCartService.getByUserId(1)).thenReturn(cart);
        when(profileService.getByUserId(1)).thenReturn(profile());
        Order saved = stubSavedOrder();

        Order result = orderService.checkout(1);

        assertSame(saved, result);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());
        Order order = orderCaptor.getValue();
        assertEquals(1, order.getUserId());
        assertEquals("789 Oak Avenue", order.getAddress());
        assertEquals("Dallas", order.getCity());
        assertEquals("TX", order.getState());
        assertEquals("75051", order.getZip());
        assertEquals(new BigDecimal("7.99"), order.getShippingAmount());
        assertNotNull(order.getDate());

        ArgumentCaptor<OrderLineItem> lineCaptor = ArgumentCaptor.forClass(OrderLineItem.class);
        verify(orderLineItemRepository, times(2)).save(lineCaptor.capture());
        List<OrderLineItem> lines = lineCaptor.getAllValues();

        OrderLineItem line1 = lineItemFor(lines, 1);
        assertEquals(42, line1.getOrderId());
        assertEquals(new BigDecimal("29.99"), line1.getSalesPrice());
        assertEquals(2, line1.getQuantity());
        assertEquals(BigDecimal.ZERO, line1.getDiscount());

        OrderLineItem line2 = lineItemFor(lines, 2);
        assertEquals(42, line2.getOrderId());
        assertEquals(new BigDecimal("15.00"), line2.getSalesPrice());
        assertEquals(1, line2.getQuantity());

        verify(shoppingCartService).clearCart(1);
    }

    @Test
    void checkout_chargesNoShippingWhenSubtotalIsExactly100() {
        ShoppingCart cart = new ShoppingCart();
        cart.add(cartItem(product(1, "50.00"), 2));

        when(shoppingCartService.getByUserId(1)).thenReturn(cart);
        when(profileService.getByUserId(1)).thenReturn(profile());
        stubSavedOrder();

        orderService.checkout(1);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());
        assertEquals(BigDecimal.ZERO, orderCaptor.getValue().getShippingAmount());
    }

    @Test
    void checkout_throwsForEmptyCartAndSavesNothing() {
        when(shoppingCartService.getByUserId(1)).thenReturn(new ShoppingCart());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout(1));

        assertEquals("Cannot checkout when no items added.", ex.getMessage());
        verify(orderRepository, never()).save(any());
        verify(orderLineItemRepository, never()).save(any());
        verify(shoppingCartService, never()).clearCart(1);
        verifyNoInteractions(profileService);
    }

    @Test
    void checkout_throwsWhenProfileNotFoundAndSavesNothing() {
        ShoppingCart cart = new ShoppingCart();
        cart.add(cartItem(product(1, "29.99"), 1));

        when(shoppingCartService.getByUserId(1)).thenReturn(cart);
        when(profileService.getByUserId(1)).thenReturn(null);

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> orderService.checkout(1));

        assertEquals("Profile not found", ex.getMessage());
        verify(orderRepository, never()).save(any());
        verify(orderLineItemRepository, never()).save(any());
        verify(shoppingCartService, never()).clearCart(1);
    }

    @Test
    void getOrdersByUserId_returnsOrdersFromRepository() {
        Order first = new Order();
        first.setOrderId(1);
        Order second = new Order();
        second.setOrderId(2);
        when(orderRepository.findByUserId(1)).thenReturn(List.of(first, second));

        List<Order> orders = orderService.getOrdersByUserId(1);

        assertEquals(List.of(first, second), orders);
        verify(orderRepository).findByUserId(1);
    }
}
