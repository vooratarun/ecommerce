package io.bootify.ecommerce.repos;

import io.bootify.ecommerce.domain.Payments;
import org.springframework.data.jpa.repository.JpaRepository;


public interface PaymentsRepository extends JpaRepository<Payments, Long> {
}
