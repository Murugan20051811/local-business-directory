package com.localdirectory.backend.business;

import com.localdirectory.backend.auth.JwtService;
import com.localdirectory.backend.config.SecurityConfig;
import com.localdirectory.backend.config.SecurityErrorHandler;
import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import com.localdirectory.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OwnerDashboardController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class OwnerDashboardControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private OwnerDashboardService dashboardService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private UserRepository userRepository;

    private static RequestPostProcessor as(Role role) {
        User user = new User();
        user.setId("ravi");
        user.setRole(role);
        return authentication(new UsernamePasswordAuthenticationToken(
                user, null, List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))));
    }

    @Test
    void dashboard_returns401ForAnonymous() throws Exception {
        mockMvc.perform(get("/api/v1/owner/dashboard"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(dashboardService);
    }

    @Test
    void dashboard_returns403ForUserAndAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/owner/dashboard").with(as(Role.USER)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/owner/dashboard").with(as(Role.ADMIN)))
                .andExpect(status().isForbidden());
        verifyNoInteractions(dashboardService);
    }

    @Test
    void dashboard_returnsOwnerScopedCounts() throws Exception {
        when(dashboardService.getDashboard(any(User.class))).thenReturn(new OwnerDashboardResponse(
                2,
                Map.of(BusinessStatus.APPROVED, 1L, BusinessStatus.PENDING, 1L,
                        BusinessStatus.REJECTED, 0L, BusinessStatus.SUSPENDED, 0L),
                3, 4, 4.3));

        mockMvc.perform(get("/api/v1/owner/dashboard").with(as(Role.OWNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listingCount").value(2))
                .andExpect(jsonPath("$.listingsByStatus.APPROVED").value(1))
                .andExpect(jsonPath("$.listingsByStatus.PENDING").value(1))
                .andExpect(jsonPath("$.offerCount").value(3))
                .andExpect(jsonPath("$.reviewCount").value(4))
                .andExpect(jsonPath("$.averageRating").value(4.3));

        verify(dashboardService).getDashboard(any(User.class));
    }
}
