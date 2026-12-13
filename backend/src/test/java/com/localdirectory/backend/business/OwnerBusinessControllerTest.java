package com.localdirectory.backend.business;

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
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OwnerBusinessController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class OwnerBusinessControllerTest {

    private static final String URL = "/api/v1/owner/businesses";

    private static final String VALID_BODY = """
            {"name":"Campus Bites","description":"Cheap eats","categorySlug":"restaurants",
             "tags":["pizza"],
             "address":{"street":"12 College Road","city":"Chennai","state":"TN","postalCode":"600025"},
             "latitude":13.0102,"longitude":80.2354,"priceRange":2,
             "hours":[{"day":"MONDAY","open":"09:00","close":"21:00","closed":false}]}
            """;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private BusinessService businessService;
    // Needed because JwtAuthenticationFilter is part of the web slice.
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    /** Logs in as OUR User type, like JwtAuthenticationFilter does. */
    private static RequestPostProcessor as(Role role) {
        User user = new User();
        user.setId("u1");
        user.setRole(role);
        return authentication(new UsernamePasswordAuthenticationToken(
                user, null, List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))));
    }

    private static OwnerBusinessResponse response() {
        return new OwnerBusinessResponse("b1", "Campus Bites", "Cheap eats", "restaurants", List.of("pizza"),
                new Address("12 College Road", "Chennai", "TN", "600025"), 13.0102, 80.2354,
                null, null, null, 2, List.of(), List.of(), BusinessStatus.PENDING, null,
                true, 0.0, 0, Instant.now(), Instant.now());
    }

    @Test
    void create_returns401WhenAnonymous() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_returns403ForNormalUser() throws Exception {
        mockMvc.perform(post(URL).with(as(Role.USER)).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_returns403ForAdmin_becauseOwnerUrlsAreOwnerOnly() throws Exception {
        mockMvc.perform(post(URL).with(as(Role.ADMIN)).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_returns201ForOwner_andPassesTheLoggedInUserToTheService() throws Exception {
        when(businessService.create(any(User.class), any(BusinessRequest.class))).thenReturn(response());

        mockMvc.perform(post(URL).with(as(Role.OWNER)).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void create_ignoresClientSuppliedStatusAndOwnerId() throws Exception {
        when(businessService.create(any(User.class), any(BusinessRequest.class))).thenReturn(response());
        String sneaky = VALID_BODY.replace("\"priceRange\":2", "\"priceRange\":2,\"status\":\"APPROVED\",\"ownerId\":\"x\"");

        mockMvc.perform(post(URL).with(as(Role.OWNER)).contentType(MediaType.APPLICATION_JSON).content(sneaky))
                .andExpect(status().isCreated());
    }

    @Test
    void create_returns400WithFieldErrorsForInvalidBody() throws Exception {
        String invalid = VALID_BODY.replace("\"latitude\":13.0102", "\"latitude\":95")
                .replace("\"priceRange\":2", "\"priceRange\":7");

        mockMvc.perform(post(URL).with(as(Role.OWNER)).contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.latitude").exists())
                .andExpect(jsonPath("$.fieldErrors.priceRange").exists());
    }

    @Test
    void setActive_returns400WhenFlagIsMissing() throws Exception {
        when(businessService.setActive(any(User.class), eq("b1"), anyBoolean())).thenReturn(response());

        mockMvc.perform(patch(URL + "/b1/active").with(as(Role.OWNER))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.active").exists());
    }
}