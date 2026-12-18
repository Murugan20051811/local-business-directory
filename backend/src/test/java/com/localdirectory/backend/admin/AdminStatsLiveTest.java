package com.localdirectory.backend.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.localdirectory.backend.auth.JwtService;
import com.localdirectory.backend.report.Report;
import com.localdirectory.backend.report.ReportRepository;
import com.localdirectory.backend.report.ReportTargetType;
import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import com.localdirectory.backend.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AdminStatsLiveTest {

    private static final String DATABASE = "admin_stats_live_" + UUID.randomUUID().toString().replace("-", "");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @LocalServerPort
    private int port;
    @Autowired private UserRepository userRepository;
    @Autowired private ReportRepository reportRepository;
    @Autowired private JwtService jwtService;
    @Autowired private MongoTemplate mongoTemplate;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.mongodb.uri", () -> "mongodb://127.0.0.1:27017/" + DATABASE);
        registry.add("spring.mongodb.database", () -> DATABASE);
        registry.add("app.jwt.secret", () -> "AQIDBAUGBwgJCgsMDQ4PEBESExQVFhcYGRobHB0eHyA=");
        registry.add("app.jwt.expiration-minutes", () -> 30);
        registry.add("app.admin.email", () -> "");
        registry.add("app.admin.password", () -> "");
    }

    @Test
    void liveEndpointReturnsMongoAggregationsToAnAdmin() throws Exception {
        User admin = new User();
        admin.setName("Live admin");
        admin.setEmail("admin-" + DATABASE + "@example.test");
        admin.setPasswordHash("not-used");
        admin.setRole(Role.ADMIN);
        admin = userRepository.save(admin);

        Report report = new Report();
        report.setReporterId("reporter");
        report.setTargetType(ReportTargetType.BUSINESS);
        report.setTargetId("business");
        report.setReason("Live stats test");
        reportRepository.save(report);
        Report duplicate = new Report();
        duplicate.setReporterId("reporter");
        duplicate.setTargetType(ReportTargetType.BUSINESS);
        duplicate.setTargetId("business");
        duplicate.setReason("Duplicate report");
        assertThatThrownBy(() -> reportRepository.save(duplicate))
                .isInstanceOf(DuplicateKeyException.class);

        HttpRequest request = HttpRequest.newBuilder(URI.create(
                        "http://localhost:" + port + "/api/v1/admin/stats"))
                .header("Authorization", "Bearer " + jwtService.generateToken(admin))
                .GET()
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(200);
        JsonNode body = OBJECT_MAPPER.readTree(response.body());
        assertThat(body.at("/usersByRole/ADMIN").asLong()).isEqualTo(1);
        assertThat(body.at("/openReportCount").asLong()).isEqualTo(1);
        assertThat(body.at("/reviewCount").asLong()).isZero();
    }

    @AfterEach
    void cleanIsolatedDatabase() {
        mongoTemplate.getDb().drop();
    }
}
