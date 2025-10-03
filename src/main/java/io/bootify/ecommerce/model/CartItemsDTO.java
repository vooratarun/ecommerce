package io.bootify.ecommerce.model;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;


public class CartItemsDTO {

    private Long cartItemId;

    @NotNull
    private Integer quantity;

    private OffsetDateTime addedAt;

    private Long cart;

    public Long getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(final Long cartItemId) {
        this.cartItemId = cartItemId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(final Integer quantity) {
        this.quantity = quantity;
    }

    public OffsetDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(final OffsetDateTime addedAt) {
        this.addedAt = addedAt;
    }

    public Long getCart() {
        return cart;
    }

    public void setCart(final Long cart) {
        this.cart = cart;
    }

}
