package com.localdirectory.backend.business;

import com.localdirectory.backend.auth.JwtService;
import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.config.SecurityConfig;
import com.localdirectory.backend.config.SecurityErrorHandler;
import com.localdirectory.backend.exception.BadRequestException;
import com.localdirectory.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NearbyBusinessController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class NearbyBusinessControllerTest {

    private static final String URL = "/api/v1/businesses/nearby";

    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;

    @MockitoBean
    private NearbyBusinessService nearbyBusinessService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void nearby_isPublic_andUsesTheDefaultRadius() throws Exception {
        when(nearbyBusinessService.search(eq(13.0), eq(80.0), eq(5.0), any(BusinessFilter.class), eq(0), eq(20)))
                .thenReturn(new PageResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get(URL).param("lat", "13.0").param("lng", "80.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void nearby_returns400WhenLatOrLngIsMissing() throws Exception {
        mockMvc.perform(get(URL).param("lat", "13.0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Missing parameter 'lng'"));
    }

    @Test
    void nearby_returns400ForNonNumericCoordinates() throws Exception {
        mockMvc.perform(get(URL).param("lat", "abc").param("lng", "80"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void nearby_returns400WhenTheServiceRejectsTheInput() throws Exception {
        when(nearbyBusinessService.search(anyDouble(), anyDouble(), anyDouble(), any(BusinessFilter.class), eq(0), eq(20)))
                .thenThrow(new BadRequestException("radiusKm must be between 0.1 and 50"));

        mockMvc.perform(get(URL).param("lat", "13").param("lng", "80").param("radiusKm", "99"))
                .andExpect(status().isBadRequest());
    }
}
