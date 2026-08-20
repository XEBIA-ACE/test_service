package com.ecommerce.platform.adapter.out.persistence.mongodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * MongoDB document that persists a shopping cart.
 *
 * <p>This class is an infrastructure concern and must <em>not</em> be used
 * outside the persistence adapter layer. The domain layer works exclusively
 * with the {@link com.ecommerce.platform.domain.model.Cart} domain model.
 *
 * <p>The document is stored in the {@code carts} collection.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "carts")
public class CartDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    @Field("user_id")
    private Long userId;

    @Builder.Default
    @Field("items")
    private List<CartItemDocument> items = new ArrayList<>();

    @CreatedDate
    @Field("created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Field("updated_at")
    private Instant updatedAt;

    // -----------------------------------------------------------------------
    // Embedded document for cart line items
    // -----------------------------------------------------------------------

    /**
     * Embedded document representing a single line item within a cart.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CartItemDocument {

        @Field("product_id")
        private String productId;

        @Field("product_name")
        private String productName;

        @Field("unit_price")
        private BigDecimal unitPrice;

        @Field("quantity")
        private int quantity;
    }
}
