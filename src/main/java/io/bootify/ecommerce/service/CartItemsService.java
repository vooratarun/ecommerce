package io.bootify.ecommerce.service;

import io.bootify.ecommerce.domain.CartItems;
import io.bootify.ecommerce.domain.Carts;
import io.bootify.ecommerce.events.BeforeDeleteCarts;
import io.bootify.ecommerce.model.CartItemsDTO;
import io.bootify.ecommerce.repos.CartItemsRepository;
import io.bootify.ecommerce.repos.CartsRepository;
import io.bootify.ecommerce.util.NotFoundException;
import io.bootify.ecommerce.util.ReferencedException;
import java.util.List;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class CartItemsService {

    private final CartItemsRepository cartItemsRepository;
    private final CartsRepository cartsRepository;

    public CartItemsService(final CartItemsRepository cartItemsRepository,
            final CartsRepository cartsRepository) {
        this.cartItemsRepository = cartItemsRepository;
        this.cartsRepository = cartsRepository;
    }

    public List<CartItemsDTO> findAll() {
        final List<CartItems> cartItemses = cartItemsRepository.findAll(Sort.by("cartItemId"));
        return cartItemses.stream()
                .map(cartItems -> mapToDTO(cartItems, new CartItemsDTO()))
                .toList();
    }

    public CartItemsDTO get(final Long cartItemId) {
        return cartItemsRepository.findById(cartItemId)
                .map(cartItems -> mapToDTO(cartItems, new CartItemsDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final CartItemsDTO cartItemsDTO) {
        final CartItems cartItems = new CartItems();
        mapToEntity(cartItemsDTO, cartItems);
        return cartItemsRepository.save(cartItems).getCartItemId();
    }

    public void update(final Long cartItemId, final CartItemsDTO cartItemsDTO) {
        final CartItems cartItems = cartItemsRepository.findById(cartItemId)
                .orElseThrow(NotFoundException::new);
        mapToEntity(cartItemsDTO, cartItems);
        cartItemsRepository.save(cartItems);
    }

    public void delete(final Long cartItemId) {
        final CartItems cartItems = cartItemsRepository.findById(cartItemId)
                .orElseThrow(NotFoundException::new);
        cartItemsRepository.delete(cartItems);
    }

    private CartItemsDTO mapToDTO(final CartItems cartItems, final CartItemsDTO cartItemsDTO) {
        cartItemsDTO.setCartItemId(cartItems.getCartItemId());
        cartItemsDTO.setQuantity(cartItems.getQuantity());
        cartItemsDTO.setAddedAt(cartItems.getAddedAt());
        cartItemsDTO.setCart(cartItems.getCart() == null ? null : cartItems.getCart().getCartId());
        return cartItemsDTO;
    }

    private CartItems mapToEntity(final CartItemsDTO cartItemsDTO, final CartItems cartItems) {
        cartItems.setQuantity(cartItemsDTO.getQuantity());
        cartItems.setAddedAt(cartItemsDTO.getAddedAt());
        final Carts cart = cartItemsDTO.getCart() == null ? null : cartsRepository.findById(cartItemsDTO.getCart())
                .orElseThrow(() -> new NotFoundException("cart not found"));
        cartItems.setCart(cart);
        return cartItems;
    }

    @EventListener(BeforeDeleteCarts.class)
    public void on(final BeforeDeleteCarts event) {
        final ReferencedException referencedException = new ReferencedException();
        final CartItems cartCartItems = cartItemsRepository.findFirstByCartCartId(event.getCartId());
        if (cartCartItems != null) {
            referencedException.setKey("carts.cartItems.cart.referenced");
            referencedException.addParam(cartCartItems.getCartItemId());
            throw referencedException;
        }
    }

}
