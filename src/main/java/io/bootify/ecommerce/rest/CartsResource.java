package io.bootify.ecommerce.rest;

import io.bootify.ecommerce.model.CartsDTO;
import io.bootify.ecommerce.service.CartsService;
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
@RequestMapping(value = "/api/cartss", produces = MediaType.APPLICATION_JSON_VALUE)
public class CartsResource {

    private final CartsService cartsService;

    public CartsResource(final CartsService cartsService) {
        this.cartsService = cartsService;
    }

    @GetMapping
    public ResponseEntity<List<CartsDTO>> getAllCartss() {
        return ResponseEntity.ok(cartsService.findAll());
    }

    @GetMapping("/{cartId}")
    public ResponseEntity<CartsDTO> getCarts(@PathVariable(name = "cartId") final Long cartId) {
        return ResponseEntity.ok(cartsService.get(cartId));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createCarts(@RequestBody @Valid final CartsDTO cartsDTO) {
        final Long createdCartId = cartsService.create(cartsDTO);
        return new ResponseEntity<>(createdCartId, HttpStatus.CREATED);
    }

    @PutMapping("/{cartId}")
    public ResponseEntity<Long> updateCarts(@PathVariable(name = "cartId") final Long cartId,
            @RequestBody @Valid final CartsDTO cartsDTO) {
        cartsService.update(cartId, cartsDTO);
        return ResponseEntity.ok(cartId);
    }

    @DeleteMapping("/{cartId}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteCarts(@PathVariable(name = "cartId") final Long cartId) {
        cartsService.delete(cartId);
        return ResponseEntity.noContent().build();
    }

}
