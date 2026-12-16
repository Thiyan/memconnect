package at.jku.memconnect.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import at.jku.memconnect.auth.service.AuthService;
import at.jku.memconnect.profile.repository.UserProfileRepository;
import at.jku.memconnect.profile.repository.VolunteerPreferenceRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    private static final String PASSWORD = "secret123";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private AuthService authService;
    @Autowired
    private UserProfileRepository profileRepository;
    @Autowired
    private VolunteerPreferenceRepository preferenceRepository;

    @Test
    void registerReturnsTokenAndSavesProfile() throws Exception {
        String email = uniqueEmail();
        JsonNode body = json(register(registration(email, "VOLUNTEER"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value(email))
                .andExpect(jsonPath("$.user.role").value("VOLUNTEER")));

        long userId = body.at("/user/id").asLong();
        assertThat(profileRepository.findByUserId(userId)).get()
                .satisfies(p -> assertThat(p.getPostalCode()).isEqualTo("4040"));
        assertThat(preferenceRepository.findByUserId(userId)).isPresent();
    }

    @Test
    void registerWithTakenEmailReturns409() throws Exception {
        String email = uniqueEmail();
        register(registration(email, "CAREGIVER")).andExpect(status().isCreated());
        register(registration(email.toUpperCase(), "CAREGIVER")).andExpect(status().isConflict());
    }

    @Test
    void registerValidatesForm() throws Exception {
        Map<String, Object> form = registration(uniqueEmail(), "ADMIN");
        form.put("confirmPassword", "different1");
        form.put("acceptTerms", false);
        register(form)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.passwordConfirmed").value("Both passwords must match"))
                .andExpect(jsonPath("$.fieldErrors.roleAllowed").exists())
                .andExpect(jsonPath("$.fieldErrors.termsAccepted").exists());
    }

    @Test
    void loginAndMe() throws Exception {
        String email = uniqueEmail();
        register(registration(email, "CAREGIVER")).andExpect(status().isCreated());

        String token = json(login(email, PASSWORD).andExpect(status().isOk())).get("token").asText();

        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.fullName").value("Alex Morgan"));
    }

    @Test
    void wrongPasswordReturns401() throws Exception {
        String email = uniqueEmail();
        register(registration(email, "CAREGIVER")).andExpect(status().isCreated());
        login(email, "wrong-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("The email or password is incorrect."));
    }

    @Test
    void meWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void forgotPasswordAlwaysReturnsSameMessage() throws Exception {
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("If an account exists for this address, a reset link will be sent."));
    }

    @Test
    void resetPasswordFlow() throws Exception {
        String email = uniqueEmail();
        register(registration(email, "CAREGIVER")).andExpect(status().isCreated());
        String resetToken = authService.requestPasswordReset(email).orElseThrow();

        String body = objectMapper.writeValueAsString(Map.of(
                "token", resetToken, "newPassword", "newSecret456", "confirmPassword", "newSecret456"));
        mockMvc.perform(post("/api/v1/auth/reset-password").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());

        login(email, PASSWORD).andExpect(status().isUnauthorized());
        login(email, "newSecret456").andExpect(status().isOk());

        // a token works only once
        mockMvc.perform(post("/api/v1/auth/reset-password").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // ---------- helpers ----------

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    private static Map<String, Object> registration(String email, String role) {
        Map<String, Object> form = new java.util.HashMap<>();
        form.put("fullName", "Alex Morgan");
        form.put("email", email);
        form.put("phone", "+43 660 1234567");
        form.put("postalCode", "4040");
        form.put("preferredLanguage", "en");
        form.put("role", role);
        form.put("password", PASSWORD);
        form.put("confirmPassword", PASSWORD);
        form.put("availabilityType", "WEEKENDS");
        form.put("weeklyHours", "3-5 hours");
        form.put("acceptTerms", true);
        form.put("acceptPrivacy", true);
        return form;
    }

    private ResultActions register(Map<String, Object> form) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(form)));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))));
    }

    private JsonNode json(ResultActions result) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString());
    }
}
