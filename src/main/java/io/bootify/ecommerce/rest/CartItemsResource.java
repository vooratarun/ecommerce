package io.bootify.ecommerce.rest;

import io.bootify.ecommerce.model.CartItemsDTO;
import io.bootify.ecommerce.service.CartItemsService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(value = "/api/cartItemss", produces = MediaType.APPLICATION_JSON_VALUE)
public class CartItemsResource {

    private final CartItemsService cartItemsService;

    public CartItemsResource(final CartItemsService cartItemsService) {
        this.cartItemsService = cartItemsService;
    }

    @GetMapping
    public ResponseEntity<List<CartItemsDTO>> getAllCartItemss() {
        return ResponseEntity.ok(cartItemsService.findAll());
    }

    @GetMapping("/{cartItemId}")
    public ResponseEntity<CartItemsDTO> getCartItems(
            @PathVariable(name = "cartItemId") final Long cartItemId) {
        return ResponseEntity.ok(cartItemsService.get(cartItemId));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createCartItems(
            @RequestBody @Valid final CartItemsDTO cartItemsDTO) {
        final Long createdCartItemId = cartItemsService.create(cartItemsDTO);
        return new ResponseEntity<>(createdCartItemId, HttpStatus.CREATED);
    }

    @PutMapping("/{cartItemId}")
    public ResponseEntity<Long> updateCartItems(
            @PathVariable(name = "cartItemId") final Long cartItemId,
            @RequestBody @Valid final CartItemsDTO cartItemsDTO) {
        cartItemsService.update(cartItemId, cartItemsDTO);
        return ResponseEntity.ok(cartItemId);
    }

    @DeleteMapping("/{cartItemId}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteCartItems(
            @PathVariable(name = "cartItemId") final Long cartItemId) {
        cartItemsService.delete(cartItemId);
        return ResponseEntity.noContent().build();
    }

}
