package io.bootify.ecommerce.service;

import io.bootify.ecommerce.domain.Categories;
import io.bootify.ecommerce.events.BeforeDeleteCategories;
import io.bootify.ecommerce.model.CategoriesDTO;
import io.bootify.ecommerce.repos.CategoriesRepository;
import io.bootify.ecommerce.util.NotFoundException;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class CategoriesService {

    private final CategoriesRepository categoriesRepository;
    private final ApplicationEventPublisher publisher;

    public CategoriesService(final CategoriesRepository categoriesRepository,
            final ApplicationEventPublisher publisher) {
        this.categoriesRepository = categoriesRepository;
        this.publisher = publisher;
    }

    public List<CategoriesDTO> findAll() {
        final List<Categories> categorieses = categoriesRepository.findAll(Sort.by("categoryId"));
        return categorieses.stream()
                .map(categories -> mapToDTO(categories, new CategoriesDTO()))
                .toList();
    }

    public CategoriesDTO get(final Long categoryId) {
        return categoriesRepository.findById(categoryId)
                .map(categories -> mapToDTO(categories, new CategoriesDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final CategoriesDTO categoriesDTO) {
        final Categories categories = new Categories();
        mapToEntity(categoriesDTO, categories);
        return categoriesRepository.save(categories).getCategoryId();
    }

    public void update(final Long categoryId, final CategoriesDTO categoriesDTO) {
        final Categories categories = categoriesRepository.findById(categoryId)
                .orElseThrow(NotFoundException::new);
        mapToEntity(categoriesDTO, categories);
        categoriesRepository.save(categories);
    }

    public void delete(final Long categoryId) {
        final Categories categories = categoriesRepository.findById(categoryId)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteCategories(categoryId));
        categoriesRepository.delete(categories);
    }

    private CategoriesDTO mapToDTO(final Categories categories, final CategoriesDTO categoriesDTO) {
        categoriesDTO.setCategoryId(categories.getCategoryId());
        categoriesDTO.setName(categories.getName());
        categoriesDTO.setDescription(categories.getDescription());
        return categoriesDTO;
    }

    private Categories mapToEntity(final CategoriesDTO categoriesDTO, final Categories categories) {
        categories.setName(categoriesDTO.getName());
        categories.setDescription(categoriesDTO.getDescription());
        return categories;
    }

}
