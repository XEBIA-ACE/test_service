package com.ecommerce.platform.adapter.in.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Inbound DTO used for both adding a new item to the cart and updating the
 * quantity of an existing item.
 *
 * <p>When used for an <em>add</em> operation all fields are required.
 * When used for an <em>update-quantity</em> operation only {@code quantity}
 * is strictly required; the controller may choose to ignore the other fields.
 *
 * @param userId      identifier of the cart owner
 * @param productId   identifier of the product
 * @param productName human-readable product name (snapshot)
 * @param unitPrice   unit price at the time of the request
 * @param quantity    desired quantity; must be at least 1
 */
public record CartItemRequest(

        @NotNull(message = "userId must not be null")
        Long userId,

        @NotBlank(message = "productId must not be blank")
        String productId,

        @NotBlank(message = "productName must not be blank")
        String productName,

        @NotNull(message = "unitPrice must not be null")
        @DecimalMin(value = "0.0", inclusive = false, message = "unitPrice must be greater than 0")
        BigDecimal unitPrice,

        @Min(value = 1, message = "quantity must be at least 1")
        int quantity
) {}
