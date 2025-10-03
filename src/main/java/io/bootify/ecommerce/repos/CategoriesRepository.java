package io.bootify.ecommerce.repos;

import io.bootify.ecommerce.domain.Categories;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CategoriesRepository extends JpaRepository<Categories, Long> {
}
