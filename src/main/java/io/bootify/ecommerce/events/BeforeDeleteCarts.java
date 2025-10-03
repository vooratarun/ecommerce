package io.bootify.ecommerce.events;


public class BeforeDeleteCarts {

    private Long cartId;

    public BeforeDeleteCarts(Long cartId) {
        this.cartId = cartId;
    }

    public Long getCartId() {
        return cartId;
    }

}
