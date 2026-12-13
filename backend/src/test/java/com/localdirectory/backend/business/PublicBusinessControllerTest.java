package com.localdirectory.backend.business;

import com.localdirectory.backend.auth.JwtService;
import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.config.SecurityConfig;
import com.localdirectory.backend.config.SecurityErrorHandler;
import com.localdirectory.backend.exception.BadRequestException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PublicBusinessController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class PublicBusinessControllerTest {

    private static final String URL = "/api/v1/businesses";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private PublicBusinessService publicBusinessService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void list_isPublic_noTokenNeeded() throws Exception {
        when(publicBusinessService.search(any(BusinessFilter.class), eq(0), eq(20)))
                .thenReturn(new PageResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void list_passesEveryParameterToTheService() throws Exception {
        when(publicBusinessService.search(any(BusinessFilter.class), eq(2), eq(10)))
                .thenReturn(new PageResponse<>(List.of(), 2, 10, 0, 0));

        mockMvc.perform(get(URL)
                        .param("q", "campus").param("category", "restaurants")
                        .param("minPrice", "2").param("maxPrice", "3").param("minRating", "4")
                        .param("studentDiscount", "true").param("sort", "rating")
                        .param("page", "2").param("size", "10"))
                .andExpect(status().isOk());

        ArgumentCaptor<BusinessFilter> captor = ArgumentCaptor.forClass(BusinessFilter.class);
        verify(publicBusinessService).search(captor.capture(), eq(2), eq(10));
        BusinessFilter f = captor.getValue();
        assertThat(f.q()).isEqualTo("campus");
        assertThat(f.category()).isEqualTo("restaurants");
        assertThat(f.minPrice()).isEqualTo(2);
        assertThat(f.maxPrice()).isEqualTo(3);
        assertThat(f.minRating()).isEqualTo(4.0);
        assertThat(f.studentDiscount()).isTrue();
        assertThat(f.sort()).isEqualTo("rating");
    }

    @Test
    void list_returns400WhenTheServiceRejectsTheInput() throws Exception {
        when(publicBusinessService.search(any(BusinessFilter.class), eq(0), eq(20)))
                .thenThrow(new BadRequestException("minPrice must be 1 to 3"));

        mockMvc.perform(get(URL).param("minPrice", "9"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("minPrice must be 1 to 3"));
    }

    @Test
    void list_returns400ForANonNumericParameter() throws Exception {
        mockMvc.perform(get(URL).param("minPrice", "abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void suggest_isPublic() throws Exception {
        when(publicBusinessService.suggest("ca"))
                .thenReturn(List.of(new BusinessSuggestion("b1", "Campus Bites", "Chennai")));

        mockMvc.perform(get(URL + "/suggest").param("q", "ca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Campus Bites"))
                .andExpect(jsonPath("$[0].city").value("Chennai"));
    }

@Test
    void detail_isPublic() throws Exception {
        when(publicBusinessService.getPublic("b1")).thenReturn(new BusinessDetail(
                "b1", "Campus Bites", "desc", "restaurants", List.of(), null, 13.0, 80.0,
                null, null, null, 2, List.of(), List.of(), 0.0, 0, false));

        mockMvc.perform(get(URL + "/b1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Campus Bites"))
                .andExpect(jsonPath("$.status").doesNotExist())
                .andExpect(jsonPath("$.ownerId").doesNotExist());
    }

    @Test
    void detail_returns404WhenNotPublic() throws Exception {
        when(publicBusinessService.getPublic("b2")).thenThrow(new ResourceNotFoundException("Business not found"));

        mockMvc.perform(get(URL + "/b2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void onlyGetIsPublic_postIsRejectedWithoutAToken() throws Exception {
        mockMvc.perform(post(URL).contentType("application/json").content("{}"))
                .andExpect(status().isUnauthorized());
    }
}