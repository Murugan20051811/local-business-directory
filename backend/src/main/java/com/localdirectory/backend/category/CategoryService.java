package com.localdirectory.backend.category;

import com.localdirectory.backend.business.BusinessRepository;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BusinessRepository businessRepository;

    public CategoryService(CategoryRepository categoryRepository, BusinessRepository businessRepository) {
        this.categoryRepository = categoryRepository;
        this.businessRepository = businessRepository;
    }

    public List<CategoryResponse> listActive() {
        return categoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public List<CategoryResponse> listAll() {
        return categoryRepository.findAll().stream()
                .sorted(java.util.Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER))
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse getBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .filter(Category::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + slug));
        return CategoryResponse.from(category);
    }

    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsBySlug(request.slug())) {
            throw new ConflictException("Category slug already exists: " + request.slug());
        }
        Category category = new Category();
        category.setName(request.name().trim());
        category.setSlug(request.slug());
        category.setDescription(request.description());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    public CategoryResponse update(String id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
        if (categoryRepository.existsBySlugAndIdNot(request.slug(), id)) {
            throw new ConflictException("Category slug already exists: " + request.slug());
        }
        if (!category.getSlug().equals(request.slug())
                && businessRepository.existsByCategorySlug(category.getSlug())) {
            throw new ConflictException("The slug of a category used by businesses cannot be changed");
        }
        category.setName(request.name().trim());
        category.setSlug(request.slug());
        category.setDescription(request.description());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    public CategoryResponse setActive(String id, boolean active) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
        category.setActive(active);
        return CategoryResponse.from(categoryRepository.save(category));
    }
}