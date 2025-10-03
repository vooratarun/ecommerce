package io.bootify.ecommerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;


public class ProductImagesDTO {

    private Long imageId;

    @NotNull
    private String imageUrl;

    @JsonProperty("isPrimary")
    private Boolean isPrimary;

    @NotNull
    private Long product;

    public Long getImageId() {
        return imageId;
    }

    public void setImageId(final Long imageId) {
        this.imageId = imageId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(final String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Boolean getIsPrimary() {
        return isPrimary;
    }

    public void setIsPrimary(final Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }

    public Long getProduct() {
        return product;
    }

    public void setProduct(final Long product) {
        this.product = product;
    }

}
