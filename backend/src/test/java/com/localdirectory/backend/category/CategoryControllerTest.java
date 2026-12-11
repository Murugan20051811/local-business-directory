package com.localdirectory.backend.category;

import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void list_returns200WithCategories() throws Exception {
        when(categoryService.listActive())
                .thenReturn(List.of(new CategoryResponse("1", "Cafes", "cafes", "Coffee")));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("cafes"));
    }

    @Test
    void getBySlug_returns404WithApiErrorWhenMissing() throws Exception {
        when(categoryService.getBySlug("nope"))
                .thenThrow(new ResourceNotFoundException("Category not found: nope"));

        mockMvc.perform(get("/api/v1/categories/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Category not found: nope"))
                .andExpect(jsonPath("$.path").value("/api/v1/categories/nope"));
    }

    @Test
    void create_returns201WhenValid() throws Exception {
        when(categoryService.create(any(CategoryRequest.class)))
                .thenReturn(new CategoryResponse("1", "Cafes", "cafes", "Coffee"));

        mockMvc.perform(post("/api/v1/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Cafes\",\"slug\":\"cafes\",\"description\":\"Coffee\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("cafes"));
    }

    @Test
    void create_returns400WithFieldErrorsWhenInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"slug\":\"Bad Slug\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.slug").exists());
    }

    @Test
    void create_returns409WhenSlugExists() throws Exception {
        when(categoryService.create(any(CategoryRequest.class)))
                .thenThrow(new ConflictException("Category slug already exists: cafes"));

        mockMvc.perform(post("/api/v1/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Cafes\",\"slug\":\"cafes\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}