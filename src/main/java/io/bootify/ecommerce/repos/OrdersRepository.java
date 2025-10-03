package io.bootify.ecommerce.repos;

import io.bootify.ecommerce.domain.Orders;
import org.springframework.data.jpa.repository.JpaRepository;


public interface OrdersRepository extends JpaRepository<Orders, Long> {

    Orders findFirstByUserUserId(Long userId);

}
