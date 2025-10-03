package io.bootify.ecommerce.repos;

import io.bootify.ecommerce.domain.Carts;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CartsRepository extends JpaRepository<Carts, Long> {

    Carts findFirstByUserUserId(Long userId);

    boolean existsByUserUserId(Long userId);

}
