package io.bootify.ecommerce.events;


public class BeforeDeleteProducts {

    private Long productId;

    public BeforeDeleteProducts(Long productId) {
        this.productId = productId;
    }

    public Long getProductId() {
        return productId;
    }

}
