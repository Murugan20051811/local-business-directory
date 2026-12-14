package com.localdirectory.backend.offer;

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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({OwnerOfferController.class, PublicOfferController.class})
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class OfferControllerTest {

    private static final String OWNER_CREATE = "/api/v1/owner/businesses/b1/offers";
    private static final String BODY = "{\"title\":\"Student Lunch\",\"studentOnly\":true,"
            + "\"startDate\":\"2026-12-01T00:00:00Z\",\"endDate\":\"2027-06-30T00:00:00Z\"}";

    @Autowired private WebApplicationContext context;
    private MockMvc mockMvc;

    @MockitoBean private OfferService offerService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private UserRepository userRepository;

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

    private static OfferResponse response() {
        return new OfferResponse("o1", "Student Lunch", null, true,
                Instant.parse("2026-12-01T00:00:00Z"), Instant.parse("2027-06-30T00:00:00Z"),
                true, OfferState.LIVE);
    }

    @Test
    void create_returns401WhenAnonymous() throws Exception {
        mockMvc.perform(post(OWNER_CREATE).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_returns403ForAUser() throws Exception {
        mockMvc.perform(post(OWNER_CREATE).with(as(Role.USER)).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_returns201ForAnOwner() throws Exception {
        when(offerService.create(any(User.class), any(String.class), any(OfferRequest.class))).thenReturn(response());

        mockMvc.perform(post(OWNER_CREATE).with(as(Role.OWNER)).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.state").value("LIVE"));
    }

    @Test
    void create_returns400WhenFieldsAreMissing() throws Exception {
        mockMvc.perform(post(OWNER_CREATE).with(as(Role.OWNER)).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.studentOnly").exists());
    }

    @Test
    void setActive_returns400WhenFlagIsMissing() throws Exception {
        mockMvc.perform(patch("/api/v1/owner/offers/o1/active").with(as(Role.OWNER))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.active").exists());
    }

    @Test
    void publicList_isOpenToAnonymousUsers() throws Exception {
        when(offerService.listPublic("b1")).thenReturn(List.of(
                new PublicOfferResponse("o1", "Student Lunch", null, true,
                        Instant.parse("2026-12-01T00:00:00Z"), Instant.parse("2027-06-30T00:00:00Z"), OfferState.LIVE)));

        mockMvc.perform(get("/api/v1/businesses/b1/offers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].state").value("LIVE"))
                .andExpect(jsonPath("$[0].businessId").doesNotExist())
                .andExpect(jsonPath("$[0].active").doesNotExist());
    }
}