package com.localdirectory.backend.category;

import com.localdirectory.backend.business.BusinessRepository;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private BusinessRepository businessRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category category(String name, String slug, boolean active) {
        Category c = new Category();
        c.setName(name);
        c.setSlug(slug);
        c.setDescription("desc");
        c.setActive(active);
        return c;
    }

    @Test
    void listActive_mapsDocumentsToResponses() {
        when(categoryRepository.findByActiveTrueOrderByNameAsc())
                .thenReturn(List.of(category("Cafes", "cafes", true)));

        List<CategoryResponse> result = categoryService.listActive();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).slug()).isEqualTo("cafes");
    }

    @Test
    void getBySlug_returnsCategoryWhenActive() {
        when(categoryRepository.findBySlug("cafes"))
                .thenReturn(Optional.of(category("Cafes", "cafes", true)));

        assertThat(categoryService.getBySlug("cafes").name()).isEqualTo("Cafes");
    }

    @Test
    void getBySlug_throwsNotFoundWhenMissing() {
        when(categoryRepository.findBySlug("nope")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getBySlug("nope"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("nope");
    }

    @Test
    void getBySlug_throwsNotFoundWhenInactive() {
        when(categoryRepository.findBySlug("old"))
                .thenReturn(Optional.of(category("Old", "old", false)));

        assertThatThrownBy(() -> categoryService.getBySlug("old"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_throwsConflictAndDoesNotSaveWhenSlugExists() {
        when(categoryRepository.existsBySlug("cafes")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.create(new CategoryRequest("Cafes", "cafes", "x")))
                .isInstanceOf(ConflictException.class);

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void create_savesTrimmedNameAndReturnsResponse() {
        when(categoryRepository.existsBySlug("cafes")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoryResponse response = categoryService.create(new CategoryRequest("  Cafes  ", "cafes", "Coffee"));

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Cafes");
        assertThat(response.slug()).isEqualTo("cafes");
    }

    @Test
    void updateRejectsDuplicateSlug() {
        Category current = category("Cafes", "cafes", true);
        current.setId("c1");
        when(categoryRepository.findById("c1")).thenReturn(Optional.of(current));
        when(categoryRepository.existsBySlugAndIdNot("restaurants", "c1")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.update("c1",
                new CategoryRequest("Restaurants", "restaurants", null)))
                .isInstanceOf(ConflictException.class);
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void deactivateSoftDisablesCategoryWithoutRemovingIt() {
        Category current = category("Cafes", "cafes", true);
        current.setId("c1");
        when(categoryRepository.findById("c1")).thenReturn(Optional.of(current));
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoryResponse response = categoryService.setActive("c1", false);

        assertThat(response.active()).isFalse();
        verify(categoryRepository).save(current);
    }

    @Test
    void updatePreventsChangingSlugWhenBusinessesUseCategory() {
        Category current = category("Cafes", "cafes", true);
        current.setId("c1");
        when(categoryRepository.findById("c1")).thenReturn(Optional.of(current));
        when(categoryRepository.existsBySlugAndIdNot("coffee", "c1")).thenReturn(false);
        when(businessRepository.existsByCategorySlug("cafes")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.update("c1",
                new CategoryRequest("Coffee", "coffee", null)))
                .isInstanceOf(ConflictException.class);
        verify(categoryRepository, never()).save(any());
    }
}