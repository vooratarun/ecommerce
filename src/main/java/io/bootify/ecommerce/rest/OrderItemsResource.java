package io.bootify.ecommerce.rest;

import io.bootify.ecommerce.model.OrderItemsDTO;
import io.bootify.ecommerce.service.OrderItemsService;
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
@RequestMapping(value = "/api/orderItemss", produces = MediaType.APPLICATION_JSON_VALUE)
public class OrderItemsResource {

    private final OrderItemsService orderItemsService;

    public OrderItemsResource(final OrderItemsService orderItemsService) {
        this.orderItemsService = orderItemsService;
    }

    @GetMapping
    public ResponseEntity<List<OrderItemsDTO>> getAllOrderItemss() {
        return ResponseEntity.ok(orderItemsService.findAll());
    }

    @GetMapping("/{orderItemId}")
    public ResponseEntity<OrderItemsDTO> getOrderItems(
            @PathVariable(name = "orderItemId") final Long orderItemId) {
        return ResponseEntity.ok(orderItemsService.get(orderItemId));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createOrderItems(
            @RequestBody @Valid final OrderItemsDTO orderItemsDTO) {
        final Long createdOrderItemId = orderItemsService.create(orderItemsDTO);
        return new ResponseEntity<>(createdOrderItemId, HttpStatus.CREATED);
    }

    @PutMapping("/{orderItemId}")
    public ResponseEntity<Long> updateOrderItems(
            @PathVariable(name = "orderItemId") final Long orderItemId,
            @RequestBody @Valid final OrderItemsDTO orderItemsDTO) {
        orderItemsService.update(orderItemId, orderItemsDTO);
        return ResponseEntity.ok(orderItemId);
    }

    @DeleteMapping("/{orderItemId}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteOrderItems(
            @PathVariable(name = "orderItemId") final Long orderItemId) {
        orderItemsService.delete(orderItemId);
        return ResponseEntity.noContent().build();
    }

}
