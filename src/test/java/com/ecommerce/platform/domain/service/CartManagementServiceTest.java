package com.ecommerce.platform.domain.service;

import com.ecommerce.platform.domain.exception.CartNotFoundException;
import com.ecommerce.platform.domain.model.Cart;
import com.ecommerce.platform.domain.model.CartItem;
import com.ecommerce.platform.domain.port.out.CartRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CartManagementService}.
 *
 * <p>All dependencies are mocked with Mockito so that these tests run without
 * any Spring context or database connections.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CartManagementService")
class CartManagementServiceTest {

    @Mock
    private CartRepositoryPort cartRepositoryPort;

    @InjectMocks
    private CartManagementService cartManagementService;

    private static final Long USER_ID = 42L;

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private CartItem buildItem(String productId, String name, String price, int qty) {
        return CartItem.builder()
                .productId(productId)
                .productName(name)
                .unitPrice(new BigDecimal(price))
                .quantity(qty)
                .build();
    }

    // -----------------------------------------------------------------------
    // Total price calculation
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("Total price calculation")
    class TotalPriceCalculation {

        @Test
        @DisplayName("empty cart has total of zero")
        void emptyCart_totalIsZero() {
            Cart cart = Cart.builder().userId(USER_ID).build();
            assertThat(cart.calculateTotalPrice())
                    .isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("single item: total = unitPrice × quantity")
        void singleItem_totalEqualsUnitPriceTimesQuantity() {
            Cart cart = Cart.builder().userId(USER_ID).build();
            cart.addItem(buildItem("P1", "Widget", "10.00", 3));

            // 10.00 × 3 = 30.00
            assertThat(cart.calculateTotalPrice())
                    .isEqualByComparingTo(new BigDecimal("30.00"));
        }

        @Test
        @DisplayName("multiple items: total is sum of all subtotals")
        void multipleItems_totalIsSumOfSubtotals() {
            Cart cart = Cart.builder().userId(USER_ID).build();
            cart.addItem(buildItem("P1", "Widget",  "10.00", 2));  // 20.00
            cart.addItem(buildItem("P2", "Gadget",  "25.50", 1));  // 25.50
            cart.addItem(buildItem("P3", "Doohickey","5.99", 4));  // 23.96

            // 20.00 + 25.50 + 23.96 = 69.46
            assertThat(cart.calculateTotalPrice())
                    .isEqualByComparingTo(new BigDecimal("69.46"));
        }

        @Test
        @DisplayName("updating quantity recalculates total correctly")
        void updateQuantity_recalculatesTotal() {
            Cart cart = Cart.builder().userId(USER_ID).build();
            cart.addItem(buildItem("P1", "Widget", "10.00", 2)); // 20.00

            cart.updateItemQuantity("P1", 5); // 50.00

            assertThat(cart.calculateTotalPrice())
                    .isEqualByComparingTo(new BigDecimal("50.00"));
        }

        @Test
        @DisplayName("removing an item recalculates total correctly")
        void removeItem_recalculatesTotal() {
            Cart cart = Cart.builder().userId(USER_ID).build();
            cart.addItem(buildItem("P1", "Widget", "10.00", 2)); // 20.00
            cart.addItem(buildItem("P2", "Gadget", "15.00", 1)); // 15.00

            cart.removeItem("P1");

            assertThat(cart.calculateTotalPrice())
                    .isEqualByComparingTo(new BigDecimal("15.00"));
        }
    }

    // -----------------------------------------------------------------------
    // addItemToCart
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("addItemToCart")
    class AddItemToCart {

        @Test
        @DisplayName("creates a new cart when user has none and saves it")
        void noExistingCart_createsNewCartAndSaves() {
            when(cartRepositoryPort.findByUserId(USER_ID)).thenReturn(Optional.empty());
            when(cartRepositoryPort.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

            CartItem item = buildItem("P1", "Widget", "9.99", 1);
            Cart result = cartManagementService.addItemToCart(USER_ID, item);

            assertThat(result.getUserId()).isEqualTo(USER_ID);
            assertThat(result.getItems()).hasSize(1);
            assertThat(result.getItems().get(0).getProductId()).isEqualTo("P1");
            verify(cartRepositoryPort).save(any(Cart.class));
        }

        @Test
        @DisplayName("adds item to existing cart and saves it")
        void existingCart_addsItemAndSaves() {
            Cart existing = Cart.builder().id("cart-1").userId(USER_ID).build();
            existing.addItem(buildItem("P1", "Widget", "9.99", 1));

            when(cartRepositoryPort.findByUserId(USER_ID)).thenReturn(Optional.of(existing));
            when(cartRepositoryPort.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

            CartItem newItem = buildItem("P2", "Gadget", "19.99", 2);
            Cart result = cartManagementService.addItemToCart(USER_ID, newItem);

            assertThat(result.getItems()).hasSize(2);
            verify(cartRepositoryPort).save(any(Cart.class));
        }

        @Test
        @DisplayName("adding same product increments quantity")
        void addSameProduct_incrementsQuantity() {
            Cart existing = Cart.builder().id("cart-1").userId(USER_ID).build();
            existing.addItem(buildItem("P1", "Widget", "9.99", 1));

            when(cartRepositoryPort.findByUserId(USER_ID)).thenReturn(Optional.of(existing));
            when(cartRepositoryPort.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

            CartItem duplicate = buildItem("P1", "Widget", "9.99", 3);
            Cart result = cartManagementService.addItemToCart(USER_ID, duplicate);

            assertThat(result.getItems()).hasSize(1);
            assertThat(result.getItems().get(0).getQuantity()).isEqualTo(4);
        }
    }

    // -----------------------------------------------------------------------
    // removeItemFromCart
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("removeItemFromCart")
    class RemoveItemFromCart {

        @Test
        @DisplayName("removes item from existing cart")
        void existingCart_removesItem() {
            Cart existing = Cart.builder().id("cart-1").userId(USER_ID).build();
            existing.addItem(buildItem("P1", "Widget", "9.99", 1));
            existing.addItem(buildItem("P2", "Gadget", "19.99", 2));

            when(cartRepositoryPort.findByUserId(USER_ID)).thenReturn(Optional.of(existing));
            when(cartRepositoryPort.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

            Cart result = cartManagementService.removeItemFromCart(USER_ID, "P1");

            assertThat(result.getItems()).hasSize(1);
            assertThat(result.getItems().get(0).getProductId()).isEqualTo("P2");
        }

        @Test
        @DisplayName("throws CartNotFoundException when cart does not exist")
        void noCart_throwsCartNotFoundException() {
            when(cartRepositoryPort.findByUserId(USER_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> cartManagementService.removeItemFromCart(USER_ID, "P1"))
                    .isInstanceOf(CartNotFoundException.class);
        }
    }

    // -----------------------------------------------------------------------
    // updateItemQuantity
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("updateItemQuantity")
    class UpdateItemQuantity {

        @Test
        @DisplayName("updates quantity of existing item")
        void existingItem_updatesQuantity() {
            Cart existing = Cart.builder().id("cart-1").userId(USER_ID).build();
            existing.addItem(buildItem("P1", "Widget", "10.00", 1));

            when(cartRepositoryPort.findByUserId(USER_ID)).thenReturn(Optional.of(existing));
            when(cartRepositoryPort.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

            Cart result = cartManagementService.updateItemQuantity(USER_ID, "P1", 7);

            assertThat(result.getItems().get(0).getQuantity()).isEqualTo(7);
            assertThat(result.calculateTotalPrice()).isEqualByComparingTo(new BigDecimal("70.00"));
        }

        @Test
        @DisplayName("throws CartNotFoundException when cart does not exist")
        void noCart_throwsCartNotFoundException() {
            when(cartRepositoryPort.findByUserId(USER_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> cartManagementService.updateItemQuantity(USER_ID, "P1", 3))
                    .isInstanceOf(CartNotFoundException.class);
        }
    }
}
