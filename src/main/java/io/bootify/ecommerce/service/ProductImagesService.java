package io.bootify.ecommerce.service;

import io.bootify.ecommerce.domain.ProductImages;
import io.bootify.ecommerce.domain.Products;
import io.bootify.ecommerce.events.BeforeDeleteProducts;
import io.bootify.ecommerce.model.ProductImagesDTO;
import io.bootify.ecommerce.repos.ProductImagesRepository;
import io.bootify.ecommerce.repos.ProductsRepository;
import io.bootify.ecommerce.util.NotFoundException;
import io.bootify.ecommerce.util.ReferencedException;
import java.util.List;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class ProductImagesService {

    private final ProductImagesRepository productImagesRepository;
    private final ProductsRepository productsRepository;

    public ProductImagesService(final ProductImagesRepository productImagesRepository,
            final ProductsRepository productsRepository) {
        this.productImagesRepository = productImagesRepository;
        this.productsRepository = productsRepository;
    }

    public List<ProductImagesDTO> findAll() {
        final List<ProductImages> productImageses = productImagesRepository.findAll(Sort.by("imageId"));
        return productImageses.stream()
                .map(productImages -> mapToDTO(productImages, new ProductImagesDTO()))
                .toList();
    }

    public ProductImagesDTO get(final Long imageId) {
        return productImagesRepository.findById(imageId)
                .map(productImages -> mapToDTO(productImages, new ProductImagesDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final ProductImagesDTO productImagesDTO) {
        final ProductImages productImages = new ProductImages();
        mapToEntity(productImagesDTO, productImages);
        return productImagesRepository.save(productImages).getImageId();
    }

    public void update(final Long imageId, final ProductImagesDTO productImagesDTO) {
        final ProductImages productImages = productImagesRepository.findById(imageId)
                .orElseThrow(NotFoundException::new);
        mapToEntity(productImagesDTO, productImages);
        productImagesRepository.save(productImages);
    }

    public void delete(final Long imageId) {
        final ProductImages productImages = productImagesRepository.findById(imageId)
                .orElseThrow(NotFoundException::new);
        productImagesRepository.delete(productImages);
    }

    private ProductImagesDTO mapToDTO(final ProductImages productImages,
            final ProductImagesDTO productImagesDTO) {
        productImagesDTO.setImageId(productImages.getImageId());
        productImagesDTO.setImageUrl(productImages.getImageUrl());
        productImagesDTO.setIsPrimary(productImages.getIsPrimary());
        productImagesDTO.setProduct(productImages.getProduct() == null ? null : productImages.getProduct().getProductId());
        return productImagesDTO;
    }

    private ProductImages mapToEntity(final ProductImagesDTO productImagesDTO,
            final ProductImages productImages) {
        productImages.setImageUrl(productImagesDTO.getImageUrl());
        productImages.setIsPrimary(productImagesDTO.getIsPrimary());
        final Products product = productImagesDTO.getProduct() == null ? null : productsRepository.findById(productImagesDTO.getProduct())
                .orElseThrow(() -> new NotFoundException("product not found"));
        productImages.setProduct(product);
        return productImages;
    }

    @EventListener(BeforeDeleteProducts.class)
    public void on(final BeforeDeleteProducts event) {
        final ReferencedException referencedException = new ReferencedException();
        final ProductImages productProductImages = productImagesRepository.findFirstByProductProductId(event.getProductId());
        if (productProductImages != null) {
            referencedException.setKey("products.productImages.product.referenced");
            referencedException.addParam(productProductImages.getImageId());
            throw referencedException;
        }
    }

}
