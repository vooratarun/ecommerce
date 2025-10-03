package io.bootify.ecommerce.service;

import io.bootify.ecommerce.domain.Carts;
import io.bootify.ecommerce.domain.User;
import io.bootify.ecommerce.events.BeforeDeleteCarts;
import io.bootify.ecommerce.events.BeforeDeleteUser;
import io.bootify.ecommerce.model.CartsDTO;
import io.bootify.ecommerce.repos.CartsRepository;
import io.bootify.ecommerce.repos.UserRepository;
import io.bootify.ecommerce.util.NotFoundException;
import io.bootify.ecommerce.util.ReferencedException;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class CartsService {

    private final CartsRepository cartsRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher publisher;

    public CartsService(final CartsRepository cartsRepository, final UserRepository userRepository,
            final ApplicationEventPublisher publisher) {
        this.cartsRepository = cartsRepository;
        this.userRepository = userRepository;
        this.publisher = publisher;
    }

    public List<CartsDTO> findAll() {
        final List<Carts> cartses = cartsRepository.findAll(Sort.by("cartId"));
        return cartses.stream()
                .map(carts -> mapToDTO(carts, new CartsDTO()))
                .toList();
    }

    public CartsDTO get(final Long cartId) {
        return cartsRepository.findById(cartId)
                .map(carts -> mapToDTO(carts, new CartsDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final CartsDTO cartsDTO) {
        final Carts carts = new Carts();
        mapToEntity(cartsDTO, carts);
        return cartsRepository.save(carts).getCartId();
    }

    public void update(final Long cartId, final CartsDTO cartsDTO) {
        final Carts carts = cartsRepository.findById(cartId)
                .orElseThrow(NotFoundException::new);
        mapToEntity(cartsDTO, carts);
        cartsRepository.save(carts);
    }

    public void delete(final Long cartId) {
        final Carts carts = cartsRepository.findById(cartId)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteCarts(cartId));
        cartsRepository.delete(carts);
    }

    private CartsDTO mapToDTO(final Carts carts, final CartsDTO cartsDTO) {
        cartsDTO.setCartId(carts.getCartId());
        cartsDTO.setSessionId(carts.getSessionId());
        cartsDTO.setCreatedAt(carts.getCreatedAt());
        cartsDTO.setUpdatedAt(carts.getUpdatedAt());
        cartsDTO.setStatus(carts.getStatus());
        cartsDTO.setUser(carts.getUser() == null ? null : carts.getUser().getUserId());
        return cartsDTO;
    }

    private Carts mapToEntity(final CartsDTO cartsDTO, final Carts carts) {
        carts.setSessionId(cartsDTO.getSessionId());
        carts.setCreatedAt(cartsDTO.getCreatedAt());
        carts.setUpdatedAt(cartsDTO.getUpdatedAt());
        carts.setStatus(cartsDTO.getStatus());
        final User user = cartsDTO.getUser() == null ? null : userRepository.findById(cartsDTO.getUser())
                .orElseThrow(() -> new NotFoundException("user not found"));
        carts.setUser(user);
        return carts;
    }

    public boolean userExists(final Long userId) {
        return cartsRepository.existsByUserUserId(userId);
    }

    @EventListener(BeforeDeleteUser.class)
    public void on(final BeforeDeleteUser event) {
        final ReferencedException referencedException = new ReferencedException();
        final Carts userCarts = cartsRepository.findFirstByUserUserId(event.getUserId());
        if (userCarts != null) {
            referencedException.setKey("user.carts.user.referenced");
            referencedException.addParam(userCarts.getCartId());
            throw referencedException;
        }
    }

}
