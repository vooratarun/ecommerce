package io.bootify.ecommerce.repos;

import io.bootify.ecommerce.domain.Addresses;
import org.springframework.data.jpa.repository.JpaRepository;


public interface AddressesRepository extends JpaRepository<Addresses, Long> {

    Addresses findFirstByUserUserId(Long userId);

    boolean existsByUserUserId(Long userId);

}
