package com.localdirectory.backend.review;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReviewController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class ReviewControllerTest {

    private static final String CREATE = "/api/v1/businesses/b1/reviews";

    @Autowired private WebApplicationContext context;
    private MockMvc mockMvc;

    @MockitoBean private ReviewService reviewService;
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

    private static ReviewResponse response() {
        return new ReviewResponse("r1", "Asha", 5, "Great", null, Instant.now(), Instant.now());
    }

    @Test
    void create_returns401WhenAnonymous() throws Exception {
        mockMvc.perform(post(CREATE).contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_returns403ForAdmin() throws Exception {
        mockMvc.perform(post(CREATE).with(as(Role.ADMIN)).contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_returns201ForUser() throws Exception {
        when(reviewService.create(any(User.class), any(String.class), any(ReviewRequest.class))).thenReturn(response());

        mockMvc.perform(post(CREATE).with(as(Role.USER)).contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName").value("Asha"));
    }

    @Test
    void create_returns400ForBadOrMissingRating() throws Exception {
        mockMvc.perform(post(CREATE).with(as(Role.USER)).contentType(MediaType.APPLICATION_JSON).content("{\"rating\":6}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.rating").exists());
        mockMvc.perform(post(CREATE).with(as(Role.USER)).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reply_isOwnerOnly() throws Exception {
        String url = "/api/v1/reviews/r1/reply";
        String body = "{\"text\":\"Thanks\"}";

        mockMvc.perform(put(url).with(as(Role.USER)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mockMvc.perform(put(url).with(as(Role.OWNER)).contentType(MediaType.APPLICATION_JSON).content("{\"text\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.text").exists());
    }

    // ---- New in 11.2: "my review" ----

    @Test
    void mine_returns401WhenAnonymous() throws Exception {
        mockMvc.perform(get(CREATE + "/mine"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mine_returns403ForAdmin() throws Exception {
        mockMvc.perform(get(CREATE + "/mine").with(as(Role.ADMIN)))
                .andExpect(status().isForbidden());
    }

    @Test
    void mine_returns200ForUser() throws Exception {
        when(reviewService.getMine(any(User.class), any(String.class))).thenReturn(response());

        mockMvc.perform(get(CREATE + "/mine").with(as(Role.USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("r1"))
                .andExpect(jsonPath("$.userId").doesNotExist());
    }
}