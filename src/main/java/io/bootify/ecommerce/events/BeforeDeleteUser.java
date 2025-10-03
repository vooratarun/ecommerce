package io.bootify.ecommerce.events;


public class BeforeDeleteUser {

    private Long userId;

    public BeforeDeleteUser(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

}
