package at.jku.memconnect.profile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;

import at.jku.memconnect.support.TestUsers;
import at.jku.memconnect.support.TestUsers.Registered;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void profileNeedsLogin() throws Exception {
        mockMvc.perform(get("/api/v1/profile/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void viewAndEditOwnProfile() throws Exception {
        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");

        mockMvc.perform(auth(get("/api/v1/profile/me"), alex.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(alex.id()))
                .andExpect(jsonPath("$.postalCode").value("4040"))
                .andExpect(jsonPath("$.preferredLanguage").value("en"))
                .andExpect(jsonPath("$.volunteerPreferences").doesNotExist());

        Map<String, Object> edit = new HashMap<>();
        edit.put("fullName", "Alex M. Morgan");
        edit.put("phone", "+43 660 7654321");
        edit.put("postalCode", "4020");
        edit.put("city", "Linz");
        edit.put("preferredLanguage", "DE");
        edit.put("bio", "Caring for my mother.");
        mockMvc.perform(auth(put("/api/v1/profile/me"), alex.token()).content(json(edit)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Alex M. Morgan"))
                .andExpect(jsonPath("$.city").value("Linz"))
                .andExpect(jsonPath("$.preferredLanguage").value("de"));

        edit.put("fullName", "");
        mockMvc.perform(auth(put("/api/v1/profile/me"), alex.token()).content(json(edit)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists());
    }

    @Test
    void onlyVolunteersHavePreferences() throws Exception {
        Registered volunteer = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");
        Registered caregiver = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Map<String, Object> prefs = Map.of("availabilityType", "WEEKENDS", "weeklyHours", "3-5 hours");

        mockMvc.perform(auth(put("/api/v1/profile/me/volunteer-preferences"), volunteer.token()).content(json(prefs)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availabilityType").value("WEEKENDS"));
        mockMvc.perform(auth(get("/api/v1/profile/me"), volunteer.token()))
                .andExpect(jsonPath("$.volunteerPreferences.weeklyHours").value("3-5 hours"));

        mockMvc.perform(auth(put("/api/v1/profile/me/volunteer-preferences"), caregiver.token()).content(json(prefs)))
                .andExpect(status().isForbidden());
    }

    @Test
    void publicProfileHidesPrivateFields() throws Exception {
        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Registered sam = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");

        mockMvc.perform(auth(get("/api/v1/profiles/" + alex.id()), sam.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alex Morgan"))
                .andExpect(jsonPath("$.initial").value("A"))
                .andExpect(jsonPath("$.role").value("CAREGIVER"))
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.phone").doesNotExist())
                .andExpect(jsonPath("$.address").doesNotExist())
                .andExpect(jsonPath("$.postalCode").doesNotExist());

        mockMvc.perform(auth(get("/api/v1/profiles/999999"), sam.token())).andExpect(status().isNotFound());
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder req, String token) {
        return req.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
