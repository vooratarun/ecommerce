package io.bootify.ecommerce.repos;

import io.bootify.ecommerce.domain.ProductImages;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductImagesRepository extends JpaRepository<ProductImages, Long> {

    ProductImages findFirstByProductProductId(Long productId);

}
