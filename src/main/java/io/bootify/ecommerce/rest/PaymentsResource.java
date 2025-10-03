package io.bootify.ecommerce.rest;

import io.bootify.ecommerce.model.PaymentsDTO;
import io.bootify.ecommerce.service.PaymentsService;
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
@RequestMapping(value = "/api/paymentss", produces = MediaType.APPLICATION_JSON_VALUE)
public class PaymentsResource {

    private final PaymentsService paymentsService;

    public PaymentsResource(final PaymentsService paymentsService) {
        this.paymentsService = paymentsService;
    }

    @GetMapping
    public ResponseEntity<List<PaymentsDTO>> getAllPaymentss() {
        return ResponseEntity.ok(paymentsService.findAll());
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentsDTO> getPayments(
            @PathVariable(name = "paymentId") final Long paymentId) {
        return ResponseEntity.ok(paymentsService.get(paymentId));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createPayments(@RequestBody @Valid final PaymentsDTO paymentsDTO) {
        final Long createdPaymentId = paymentsService.create(paymentsDTO);
        return new ResponseEntity<>(createdPaymentId, HttpStatus.CREATED);
    }

    @PutMapping("/{paymentId}")
    public ResponseEntity<Long> updatePayments(
            @PathVariable(name = "paymentId") final Long paymentId,
            @RequestBody @Valid final PaymentsDTO paymentsDTO) {
        paymentsService.update(paymentId, paymentsDTO);
        return ResponseEntity.ok(paymentId);
    }

    @DeleteMapping("/{paymentId}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deletePayments(
            @PathVariable(name = "paymentId") final Long paymentId) {
        paymentsService.delete(paymentId);
        return ResponseEntity.noContent().build();
    }

}
