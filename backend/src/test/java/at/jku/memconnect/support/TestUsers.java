package at.jku.memconnect.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.repository.UserRepository;

/** Gets tokens for integration tests: a new caregiver via /register, or an admin created directly. */
public final class TestUsers {

    private TestUsers() {
    }

    /** A registered test user: token for the Authorization header, and the user id. */
    public record Registered(String token, long id) {
    }

    public static String caregiverToken(MockMvc mockMvc, ObjectMapper objectMapper) throws Exception {
        return register(mockMvc, objectMapper, "CAREGIVER").token();
    }

    /** Registers a new user with the given role (CAREGIVER, VOLUNTEER, SPECIALIST, PATIENT). */
    public static Registered register(MockMvc mockMvc, ObjectMapper objectMapper, String role) throws Exception {
        Map<String, Object> form = new HashMap<>();
        form.put("fullName", "Alex Morgan");
        form.put("email", "user-" + UUID.randomUUID() + "@example.com");
        form.put("phone", "+43 660 1234567");
        form.put("postalCode", "4040");
        form.put("role", role);
        form.put("password", "secret123");
        form.put("confirmPassword", "secret123");
        form.put("acceptTerms", true);
        form.put("acceptPrivacy", true);
        String body = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(form)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        var json = objectMapper.readTree(body);
        return new Registered(json.get("token").asText(), json.at("/user/id").asLong());
    }

    public static String adminToken(MockMvc mockMvc, ObjectMapper objectMapper, UserRepository users,
            PasswordEncoder encoder) throws Exception {
        String email = "admin-" + UUID.randomUUID() + "@example.com";
        User admin = new User();
        admin.setEmail(email);
        admin.setPasswordHash(encoder.encode("admin1234"));
        admin.setDisplayName("Admin");
        admin.setRole(Role.ADMIN);
        admin.setTermsAcceptedAt(Instant.now());
        admin.setPrivacyAcceptedAt(Instant.now());
        users.save(admin);
        String body = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", "admin1234"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("token").asText();
    }
}
