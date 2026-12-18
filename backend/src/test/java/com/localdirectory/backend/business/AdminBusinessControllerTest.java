package com.localdirectory.backend.business;

import com.localdirectory.backend.auth.JwtService;
import com.localdirectory.backend.config.SecurityConfig;
import com.localdirectory.backend.config.SecurityErrorHandler;
import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import com.localdirectory.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminBusinessController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class AdminBusinessControllerTest {

    private static final String URL = "/api/v1/admin/businesses";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private AdminBusinessService adminBusinessService;
    @MockitoBean
    private BusinessStatusNotifier businessStatusNotifier;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private static RequestPostProcessor as(Role role) {
        User user = new User();
        user.setId("u1");
        user.setRole(role);
        return authentication(new UsernamePasswordAuthenticationToken(
                user, null, List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))));
    }

    private static AdminBusinessResponse response(BusinessStatus status) {
        return new AdminBusinessResponse("b1", "owner1", "Campus Bites", "desc", "restaurants",
                new Address("12 College Road", "Chennai", "TN", "600025"), 13.0102, 80.2354,
                null, null, null, status, null, true, Instant.now(), Instant.now());
    }

    @Test
    void queue_returns401WhenAnonymous() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void queue_returns403ForOwner_andForUser() throws Exception {
        mockMvc.perform(get(URL).with(as(Role.OWNER))).andExpect(status().isForbidden());
        mockMvc.perform(get(URL).with(as(Role.USER))).andExpect(status().isForbidden());
    }

    @Test
    void queue_returns200ForAdmin() throws Exception {
        when(adminBusinessService.queue(eq(BusinessStatus.PENDING), eq(0), eq(20)))
                .thenReturn(new PageResponse<>(List.of(response(BusinessStatus.PENDING)), 0, 20, 1, 1));

        mockMvc.perform(get(URL).with(as(Role.ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void queue_returns400NotAServerErrorForUnknownStatusValue() throws Exception {
        mockMvc.perform(get(URL + "?status=NOPE").with(as(Role.ADMIN)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changeStatus_returns200ForAdmin() throws Exception {
        when(adminBusinessService.changeStatus(eq("b1"), any(StatusChangeRequest.class)))
                .thenReturn(response(BusinessStatus.APPROVED));

        mockMvc.perform(patch(URL + "/b1/status").with(as(Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void changeStatus_returns403ForOwner() throws Exception {
        mockMvc.perform(patch(URL + "/b1/status").with(as(Role.OWNER))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void changeStatus_returns400WhenStatusMissingOrUnknown() throws Exception {
        mockMvc.perform(patch(URL + "/b1/status").with(as(Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.status").exists());

        mockMvc.perform(patch(URL + "/b1/status").with(as(Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DONE\"}"))
                .andExpect(status().isBadRequest());
    }
}