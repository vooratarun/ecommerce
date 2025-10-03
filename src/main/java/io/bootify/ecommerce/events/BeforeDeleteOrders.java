package io.bootify.ecommerce.events;


public class BeforeDeleteOrders {

    private Long orderId;

    public BeforeDeleteOrders(Long orderId) {
        this.orderId = orderId;
    }

    public Long getOrderId() {
        return orderId;
    }

}
