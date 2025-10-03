package io.bootify.ecommerce.service;

import io.bootify.ecommerce.domain.Categories;
import io.bootify.ecommerce.domain.Products;
import io.bootify.ecommerce.events.BeforeDeleteCategories;
import io.bootify.ecommerce.events.BeforeDeleteProducts;
import io.bootify.ecommerce.model.ProductsDTO;
import io.bootify.ecommerce.repos.CategoriesRepository;
import io.bootify.ecommerce.repos.ProductsRepository;
import io.bootify.ecommerce.util.NotFoundException;
import io.bootify.ecommerce.util.ReferencedException;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class ProductsService {

    private final ProductsRepository productsRepository;
    private final CategoriesRepository categoriesRepository;
    private final ApplicationEventPublisher publisher;

    public ProductsService(final ProductsRepository productsRepository,
            final CategoriesRepository categoriesRepository,
            final ApplicationEventPublisher publisher) {
        this.productsRepository = productsRepository;
        this.categoriesRepository = categoriesRepository;
        this.publisher = publisher;
    }

    public List<ProductsDTO> findAll() {
        final List<Products> productses = productsRepository.findAll(Sort.by("productId"));
        return productses.stream()
                .map(products -> mapToDTO(products, new ProductsDTO()))
                .toList();
    }

    public ProductsDTO get(final Long productId) {
        return productsRepository.findById(productId)
                .map(products -> mapToDTO(products, new ProductsDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final ProductsDTO productsDTO) {
        final Products products = new Products();
        mapToEntity(productsDTO, products);
        return productsRepository.save(products).getProductId();
    }

    public void update(final Long productId, final ProductsDTO productsDTO) {
        final Products products = productsRepository.findById(productId)
                .orElseThrow(NotFoundException::new);
        mapToEntity(productsDTO, products);
        productsRepository.save(products);
    }

    public void delete(final Long productId) {
        final Products products = productsRepository.findById(productId)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteProducts(productId));
        productsRepository.delete(products);
    }

    private ProductsDTO mapToDTO(final Products products, final ProductsDTO productsDTO) {
        productsDTO.setProductId(products.getProductId());
        productsDTO.setName(products.getName());
        productsDTO.setDescription(products.getDescription());
        productsDTO.setPrice(products.getPrice());
        productsDTO.setStockQuantity(products.getStockQuantity());
        productsDTO.setSku(products.getSku());
        productsDTO.setCreatedAt(products.getCreatedAt());
        productsDTO.setUpdatedAt(products.getUpdatedAt());
        productsDTO.setCategory(products.getCategory() == null ? null : products.getCategory().getCategoryId());
        return productsDTO;
    }

    private Products mapToEntity(final ProductsDTO productsDTO, final Products products) {
        products.setName(productsDTO.getName());
        products.setDescription(productsDTO.getDescription());
        products.setPrice(productsDTO.getPrice());
        products.setStockQuantity(productsDTO.getStockQuantity());
        products.setSku(productsDTO.getSku());
        products.setCreatedAt(productsDTO.getCreatedAt());
        products.setUpdatedAt(productsDTO.getUpdatedAt());
        final Categories category = productsDTO.getCategory() == null ? null : categoriesRepository.findById(productsDTO.getCategory())
                .orElseThrow(() -> new NotFoundException("category not found"));
        products.setCategory(category);
        return products;
    }

    public boolean categoryExists(final Long categoryId) {
        return productsRepository.existsByCategoryCategoryId(categoryId);
    }

    @EventListener(BeforeDeleteCategories.class)
    public void on(final BeforeDeleteCategories event) {
        final ReferencedException referencedException = new ReferencedException();
        final Products categoryProducts = productsRepository.findFirstByCategoryCategoryId(event.getCategoryId());
        if (categoryProducts != null) {
            referencedException.setKey("categories.products.category.referenced");
            referencedException.addParam(categoryProducts.getProductId());
            throw referencedException;
        }
    }

}
