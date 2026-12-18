package com.localdirectory.backend.category;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import com.localdirectory.backend.auth.JwtService;
import com.localdirectory.backend.config.SecurityConfig;
import com.localdirectory.backend.config.SecurityErrorHandler;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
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
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class CategoryControllerTest {

    private static final String CREATE_URL = "/api/v1/admin/categories";
    private static final String VALID_BODY = "{\"name\":\"Cafes\",\"slug\":\"cafes\",\"description\":\"Coffee\"}";

        @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @MockitoBean
    private CategoryService categoryService;

    // Needed because JwtAuthenticationFilter is part of the web slice.
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;

    // ---------- public reads ----------

    @Test
    void list_isPublic_andReturns200() throws Exception {
        when(categoryService.listActive())
                .thenReturn(List.of(new CategoryResponse("1", "Cafes", "cafes", "Coffee", true)));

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

    // ---------- admin-only create: access rules ----------

    @Test
    void create_returns401WhenAnonymous() throws Exception {
        mockMvc.perform(post(CREATE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithMockUser(roles = "USER")
    void create_returns403ForNormalUser() throws Exception {
        mockMvc.perform(post(CREATE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    // ---------- admin-only create: behaviour ----------

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_returns201ForAdmin() throws Exception {
        when(categoryService.create(any(CategoryRequest.class)))
                .thenReturn(new CategoryResponse("1", "Cafes", "cafes", "Coffee", true));

        mockMvc.perform(post(CREATE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("cafes"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_returns400WithFieldErrorsWhenInvalid() throws Exception {
        mockMvc.perform(post(CREATE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"slug\":\"Bad Slug\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.slug").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_returns409WhenSlugExists() throws Exception {
        when(categoryService.create(any(CategoryRequest.class)))
                .thenThrow(new ConflictException("Category slug already exists: cafes"));

        mockMvc.perform(post(CREATE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Cafes\",\"slug\":\"cafes\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}