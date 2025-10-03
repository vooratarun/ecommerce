package io.bootify.ecommerce.rest;

import io.bootify.ecommerce.model.AddressesDTO;
import io.bootify.ecommerce.service.AddressesService;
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
@RequestMapping(value = "/api/addressess", produces = MediaType.APPLICATION_JSON_VALUE)
public class AddressesResource {

    private final AddressesService addressesService;

    public AddressesResource(final AddressesService addressesService) {
        this.addressesService = addressesService;
    }

    @GetMapping
    public ResponseEntity<List<AddressesDTO>> getAllAddressess() {
        return ResponseEntity.ok(addressesService.findAll());
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressesDTO> getAddresses(
            @PathVariable(name = "addressId") final Long addressId) {
        return ResponseEntity.ok(addressesService.get(addressId));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createAddresses(
            @RequestBody @Valid final AddressesDTO addressesDTO) {
        final Long createdAddressId = addressesService.create(addressesDTO);
        return new ResponseEntity<>(createdAddressId, HttpStatus.CREATED);
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<Long> updateAddresses(
            @PathVariable(name = "addressId") final Long addressId,
            @RequestBody @Valid final AddressesDTO addressesDTO) {
        addressesService.update(addressId, addressesDTO);
        return ResponseEntity.ok(addressId);
    }

    @DeleteMapping("/{addressId}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteAddresses(
            @PathVariable(name = "addressId") final Long addressId) {
        addressesService.delete(addressId);
        return ResponseEntity.noContent().build();
    }

}
