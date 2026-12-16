package at.jku.memconnect.notification;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;

import at.jku.memconnect.notification.model.NotificationType;
import at.jku.memconnect.notification.service.NotificationService;
import at.jku.memconnect.support.TestUsers;
import at.jku.memconnect.support.TestUsers.Registered;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private NotificationService notificationService;

    @Test
    void listCountReadAndReadAll() throws Exception {
        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        long first = notificationService.notify(alex.id(), NotificationType.MEMBUDDY_REPLY,
                "A volunteer replied to your message", "/membuddy/1").getId();
        notificationService.notify(alex.id(), NotificationType.EVENT, "New event: Community Walk", "/events/1");

        mockMvc.perform(auth(get("/api/v1/notifications/unread-count"), alex.token()))
                .andExpect(jsonPath("$.unread").value(2));
        mockMvc.perform(auth(get("/api/v1/notifications"), alex.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].title").value("New event: Community Walk")); // newest first

        mockMvc.perform(auth(post("/api/v1/notifications/" + first + "/read"), alex.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));
        mockMvc.perform(auth(get("/api/v1/notifications").param("unreadOnly", "true"), alex.token()))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(auth(post("/api/v1/notifications/read-all"), alex.token())).andExpect(status().isOk());
        mockMvc.perform(auth(get("/api/v1/notifications/unread-count"), alex.token()))
                .andExpect(jsonPath("$.unread").value(0));
    }

    @Test
    void othersNotificationsAreHidden() throws Exception {
        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Registered sam = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");
        long alexs = notificationService.notify(alex.id(), NotificationType.BADGE_EARNED, "You earned a badge", null)
                .getId();

        mockMvc.perform(auth(get("/api/v1/notifications"), sam.token()))
                .andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(auth(post("/api/v1/notifications/" + alexs + "/read"), sam.token()))
                .andExpect(status().isNotFound());
        mockMvc.perform(auth(delete("/api/v1/notifications/" + alexs), sam.token()))
                .andExpect(status().isNotFound());

        mockMvc.perform(auth(delete("/api/v1/notifications/" + alexs), alex.token()))
                .andExpect(status().isNoContent());
    }

    @Test
    void needsLogin() throws Exception {
        mockMvc.perform(get("/api/v1/notifications")).andExpect(status().isUnauthorized());
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder req, String token) {
        return req.header("Authorization", "Bearer " + token);
    }
}
