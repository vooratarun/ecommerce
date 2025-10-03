package io.bootify.ecommerce.repos;

import io.bootify.ecommerce.domain.Products;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductsRepository extends JpaRepository<Products, Long> {

    Products findFirstByCategoryCategoryId(Long categoryId);

    boolean existsByCategoryCategoryId(Long categoryId);

}
