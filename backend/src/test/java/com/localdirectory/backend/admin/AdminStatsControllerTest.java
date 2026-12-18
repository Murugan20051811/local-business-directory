package com.localdirectory.backend.admin;

import com.localdirectory.backend.auth.JwtService;
import com.localdirectory.backend.config.SecurityConfig;
import com.localdirectory.backend.config.SecurityErrorHandler;
import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import com.localdirectory.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminStatsController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class AdminStatsControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private AdminStatsService adminStatsService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void stats_requiresAdminRole() throws Exception {
        mockMvc.perform(get("/api/v1/admin/stats")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/stats").with(as(Role.USER))).andExpect(status().isForbidden());
    }

    @Test
    void stats_returnsAggregatedCountsToAdmin() throws Exception {
        when(adminStatsService.getStats()).thenReturn(new AdminStatsResponse(
                Map.of(Role.USER, 4L),
                Map.of(com.localdirectory.backend.business.BusinessStatus.PENDING, 3L),
                12L, 2L));

        mockMvc.perform(get("/api/v1/admin/stats").with(as(Role.ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usersByRole.USER").value(4))
                .andExpect(jsonPath("$.businessesByStatus.PENDING").value(3))
                .andExpect(jsonPath("$.reviewCount").value(12))
                .andExpect(jsonPath("$.openReportCount").value(2));
    }

    private static RequestPostProcessor as(Role role) {
        User user = new User();
        user.setId("u1");
        user.setRole(role);
        return authentication(new UsernamePasswordAuthenticationToken(
                user, null, List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))));
    }
}
