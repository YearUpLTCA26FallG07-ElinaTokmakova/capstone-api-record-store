package org.yearup.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.cart.CartItem;
import org.yearup.models.cart.ShoppingCart;
import org.yearup.models.product.Product;
import org.yearup.repository.ShoppingCartRepository;
import org.yearup.service.ProductService;
import org.yearup.service.ShoppingCartService;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest {

    @Mock
    private ShoppingCartRepository shoppingCartRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ShoppingCartService shoppingCartService;

    private Product product(int id, String price) {
        return new Product(id, "Product " + id, new BigDecimal(price), 1,
                "desc", "Rock", 10, false, "img.jpg");
    }

    private CartItem cartItem(int userId, int productId, int quantity) {
        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        return item;
    }

    @Test
    void getByUserId_buildsCartWithProductsQuantitiesAndTotal() {
        when(shoppingCartRepository.findByUserId(1))
                .thenReturn(List.of(cartItem(1, 1, 2), cartItem(1, 2, 1)));
        when(productService.getById(1)).thenReturn(product(1, "29.99"));
        when(productService.getById(2)).thenReturn(product(2, "32.99"));

        ShoppingCart cart = shoppingCartService.getByUserId(1);

        assertEquals(2, cart.getItems().size());
        assertEquals(2, cart.getItems().get(1).getQuantity());
        assertEquals(1, cart.getItems().get(2).getQuantity());
        assertEquals(new BigDecimal("92.97"), cart.getTotal());
    }

    @Test
    void getByUserId_skipsCartItemsWhoseProductNoLongerExists() {
        when(shoppingCartRepository.findByUserId(1))
                .thenReturn(List.of(cartItem(1, 1, 1), cartItem(1, 99, 5)));
        when(productService.getById(1)).thenReturn(product(1, "29.99"));
        when(productService.getById(99)).thenReturn(null);

        ShoppingCart cart = shoppingCartService.getByUserId(1);

        assertEquals(1, cart.getItems().size());
        assertTrue(cart.contains(1));
        assertEquals(new BigDecimal("29.99"), cart.getTotal());
    }

    @Test
    void getByUserId_returnsEmptyCartWhenUserHasNoCartItems() {
        when(shoppingCartRepository.findByUserId(1)).thenReturn(List.of());

        ShoppingCart cart = shoppingCartService.getByUserId(1);

        assertTrue(cart.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, cart.getTotal());
    }

    @Test
    void addProductToCart_throwsWhenProductNotFoundAndSavesNothing() {
        when(productService.getById(99)).thenReturn(null);

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> shoppingCartService.addProductToCart(1, 99));

        assertEquals("Product not found.", ex.getMessage());
        verify(shoppingCartRepository, never()).save(any());
        verify(shoppingCartRepository, never()).findByUserIdAndProductId(anyInt(), anyInt());
    }

    @Test
    void addProductToCart_incrementsQuantityWhenProductAlreadyInCart() {
        CartItem existing = cartItem(1, 1, 2);
        when(productService.getById(1)).thenReturn(product(1, "10.00"));
        when(shoppingCartRepository.findByUserIdAndProductId(1, 1)).thenReturn(existing);
        when(shoppingCartRepository.findByUserId(1)).thenReturn(List.of(existing));

        ShoppingCart cart = shoppingCartService.addProductToCart(1, 1);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(shoppingCartRepository).save(captor.capture());
        assertEquals(3, captor.getValue().getQuantity());
        assertEquals(3, cart.getItems().get(1).getQuantity());
        assertEquals(new BigDecimal("30.00"), cart.getTotal());
    }

    @Test
    void addProductToCart_insertsNewCartItemWithQuantityOneWhenNotInCart() {
        when(productService.getById(2)).thenReturn(product(2, "32.99"));
        when(shoppingCartRepository.findByUserIdAndProductId(1, 2)).thenReturn(null);
        when(shoppingCartRepository.findByUserId(1)).thenReturn(List.of(cartItem(1, 2, 1)));

        ShoppingCart cart = shoppingCartService.addProductToCart(1, 2);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(shoppingCartRepository).save(captor.capture());
        assertEquals(1, captor.getValue().getUserId());
        assertEquals(2, captor.getValue().getProductId());
        assertEquals(1, captor.getValue().getQuantity());
        assertEquals(1, cart.getItems().get(2).getQuantity());
    }

    @Test
    void updateCartItemQuantity_throwsForZeroQuantityAndDoesNotTouchRepository() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.updateCartItemQuantity(1, 1, 0));

        assertEquals("Quantity must be greater than 0.", ex.getMessage());
        verifyNoInteractions(shoppingCartRepository);
    }

    @Test
    void updateCartItemQuantity_throwsForNegativeQuantityAndDoesNotTouchRepository() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.updateCartItemQuantity(1, 1, -5));

        assertEquals("Quantity must be greater than 0.", ex.getMessage());
        verifyNoInteractions(shoppingCartRepository);
    }

    @Test
    void updateCartItemQuantity_throwsWhenProductNotInCartAndSavesNothing() {
        when(shoppingCartRepository.findByUserIdAndProductId(1, 9)).thenReturn(null);

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> shoppingCartService.updateCartItemQuantity(1, 9, 3));

        assertEquals("Product not in cart.", ex.getMessage());
        verify(shoppingCartRepository, never()).save(any());
    }

    @Test
    void updateCartItemQuantity_updatesAndPersistsNewQuantity() {
        CartItem existing = cartItem(1, 1, 1);
        when(shoppingCartRepository.findByUserIdAndProductId(1, 1)).thenReturn(existing);
        when(shoppingCartRepository.findByUserId(1)).thenReturn(List.of(existing));
        when(productService.getById(1)).thenReturn(product(1, "10.00"));

        ShoppingCart cart = shoppingCartService.updateCartItemQuantity(1, 1, 5);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(shoppingCartRepository).save(captor.capture());
        assertEquals(5, captor.getValue().getQuantity());
        assertEquals(5, cart.getItems().get(1).getQuantity());
        assertEquals(new BigDecimal("50.00"), cart.getTotal());
    }

    @Test
    void clearCart_deletesAllCartItemsForUser() {
        shoppingCartService.clearCart(1);

        verify(shoppingCartRepository).deleteByUserId(1);
    }
}
