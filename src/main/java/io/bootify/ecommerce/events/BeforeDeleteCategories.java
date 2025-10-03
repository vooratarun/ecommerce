package io.bootify.ecommerce.events;


public class BeforeDeleteCategories {

    private Long categoryId;

    public BeforeDeleteCategories(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

}
