package io.bootify.ecommerce.repos;

import io.bootify.ecommerce.domain.CartItems;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CartItemsRepository extends JpaRepository<CartItems, Long> {

    CartItems findFirstByCartCartId(Long cartId);

}
