package io.bootify.ecommerce.repos;

import io.bootify.ecommerce.domain.OrderItems;
import org.springframework.data.jpa.repository.JpaRepository;


public interface OrderItemsRepository extends JpaRepository<OrderItems, Long> {

    OrderItems findFirstByOrderItemsOrderId(Long orderId);

    OrderItems findFirstByProductProductId(Long productId);

    boolean existsByProductProductId(Long productId);

}
