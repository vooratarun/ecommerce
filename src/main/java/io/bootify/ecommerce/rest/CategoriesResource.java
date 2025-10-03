package io.bootify.ecommerce.rest;

import io.bootify.ecommerce.model.CategoriesDTO;
import io.bootify.ecommerce.service.CategoriesService;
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
@RequestMapping(value = "/api/categoriess", produces = MediaType.APPLICATION_JSON_VALUE)
public class CategoriesResource {

    private final CategoriesService categoriesService;

    public CategoriesResource(final CategoriesService categoriesService) {
        this.categoriesService = categoriesService;
    }

    @GetMapping
    public ResponseEntity<List<CategoriesDTO>> getAllCategoriess() {
        return ResponseEntity.ok(categoriesService.findAll());
    }

    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoriesDTO> getCategories(
            @PathVariable(name = "categoryId") final Long categoryId) {
        return ResponseEntity.ok(categoriesService.get(categoryId));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createCategories(
            @RequestBody @Valid final CategoriesDTO categoriesDTO) {
        final Long createdCategoryId = categoriesService.create(categoriesDTO);
        return new ResponseEntity<>(createdCategoryId, HttpStatus.CREATED);
    }

    @PutMapping("/{categoryId}")
    public ResponseEntity<Long> updateCategories(
            @PathVariable(name = "categoryId") final Long categoryId,
            @RequestBody @Valid final CategoriesDTO categoriesDTO) {
        categoriesService.update(categoryId, categoriesDTO);
        return ResponseEntity.ok(categoryId);
    }

    @DeleteMapping("/{categoryId}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteCategories(
            @PathVariable(name = "categoryId") final Long categoryId) {
        categoriesService.delete(categoryId);
        return ResponseEntity.noContent().build();
    }

}
