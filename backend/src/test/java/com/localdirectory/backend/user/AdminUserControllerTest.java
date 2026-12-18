package com.localdirectory.backend.user;

import com.localdirectory.backend.auth.JwtService;
import com.localdirectory.backend.config.SecurityConfig;
import com.localdirectory.backend.config.SecurityErrorHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminUserController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class AdminUserControllerTest {

    @Autowired private WebApplicationContext context;
    private MockMvc mockMvc;
    @MockitoBean private UserRepository userRepository;
    @MockitoBean private JwtService jwtService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void listIsAdminOnlyAndDoesNotExposePasswordHash() throws Exception {
        User user = user("u2", Role.USER);
        when(userRepository.findAll(any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user)));

        mockMvc.perform(get("/api/v1/admin/users").with(as(Role.USER, "u1")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/users").with(as(Role.ADMIN, "u1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("u2@example.test"))
                .andExpect(jsonPath("$.content[0].enabled").value(true))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("passwordHash"))));
    }

    @Test
    void adminCannotDisableSelfButCanDisableAnotherAccount() throws Exception {
        User admin = user("admin1", Role.ADMIN);
        User member = user("u2", Role.USER);
        when(userRepository.findById("u2")).thenReturn(Optional.of(member));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(patch("/api/v1/admin/users/admin1/enabled").with(as(Role.ADMIN, "admin1"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"enabled\":false}"))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/v1/admin/users/u2/enabled").with(as(Role.ADMIN, admin.getId()))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"enabled\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));
    }

    private static User user(String id, Role role) {
        User user = new User();
        user.setId(id);
        user.setName("Test");
        user.setEmail(id + "@example.test");
        user.setPasswordHash("never-return-this");
        user.setRole(role);
        return user;
    }

    private static RequestPostProcessor as(Role role, String id) {
        User user = user(id, role);
        return authentication(new UsernamePasswordAuthenticationToken(user, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))));
    }
}
