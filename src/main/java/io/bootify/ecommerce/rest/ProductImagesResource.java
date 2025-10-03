package io.bootify.ecommerce.rest;

import io.bootify.ecommerce.model.ProductImagesDTO;
import io.bootify.ecommerce.service.ProductImagesService;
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
@RequestMapping(value = "/api/productImagess", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductImagesResource {

    private final ProductImagesService productImagesService;

    public ProductImagesResource(final ProductImagesService productImagesService) {
        this.productImagesService = productImagesService;
    }

    @GetMapping
    public ResponseEntity<List<ProductImagesDTO>> getAllProductImagess() {
        return ResponseEntity.ok(productImagesService.findAll());
    }

    @GetMapping("/{imageId}")
    public ResponseEntity<ProductImagesDTO> getProductImages(
            @PathVariable(name = "imageId") final Long imageId) {
        return ResponseEntity.ok(productImagesService.get(imageId));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createProductImages(
            @RequestBody @Valid final ProductImagesDTO productImagesDTO) {
        final Long createdImageId = productImagesService.create(productImagesDTO);
        return new ResponseEntity<>(createdImageId, HttpStatus.CREATED);
    }

    @PutMapping("/{imageId}")
    public ResponseEntity<Long> updateProductImages(
            @PathVariable(name = "imageId") final Long imageId,
            @RequestBody @Valid final ProductImagesDTO productImagesDTO) {
        productImagesService.update(imageId, productImagesDTO);
        return ResponseEntity.ok(imageId);
    }

    @DeleteMapping("/{imageId}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteProductImages(
            @PathVariable(name = "imageId") final Long imageId) {
        productImagesService.delete(imageId);
        return ResponseEntity.noContent().build();
    }

}
