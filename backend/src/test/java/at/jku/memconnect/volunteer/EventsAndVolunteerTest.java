package at.jku.memconnect.volunteer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.support.TransactionTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import at.jku.memconnect.event.model.EventVolunteerStatus;
import at.jku.memconnect.event.repository.EventRepository;
import at.jku.memconnect.event.repository.EventVolunteerRepository;
import at.jku.memconnect.support.TestUsers;
import at.jku.memconnect.support.TestUsers.Registered;

/** Create Event, Accept Events, support requests -> tasks, hours and the volunteer dashboard. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EventsAndVolunteerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private EventVolunteerRepository eventVolunteerRepository;
    @Autowired
    private TransactionTemplate tx;

    // ---------- events ----------

    @Test
    void createEventValidatesTheForm() throws Exception {
        Registered organizer = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Map<String, Object> form = event("Community Walk", 2);
        form.put("startsAt", Instant.now().minus(1, ChronoUnit.DAYS).toString());
        form.put("contactInfo", "abc");
        mockMvc.perform(auth(post("/api/v1/events"), organizer).content(json(form)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.startsAt").value("Choose a future date and time."))
                .andExpect(jsonPath("$.fieldErrors.contactInfo").value("Enter a valid email address or phone number."));
    }

    @Test
    void volunteersAcceptEventsUntilFull() throws Exception {
        Registered organizer = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Registered v1 = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");
        Registered v2 = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");
        long eventId = id(mockMvc.perform(auth(post("/api/v1/events"), organizer).content(json(event("Community Lunch", 1))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.spotsLeft").value(1))
                .andExpect(jsonPath("$.canEdit").value(true)));

        mockMvc.perform(auth(post("/api/v1/events/" + eventId + "/volunteers"), organizer))
                .andExpect(status().isForbidden()); // only volunteers
        mockMvc.perform(auth(post("/api/v1/events/" + eventId + "/volunteers"), v1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.acceptedByMe").value(true))
                .andExpect(jsonPath("$.spotsLeft").value(0));
        mockMvc.perform(auth(post("/api/v1/events/" + eventId + "/volunteers"), v1))
                .andExpect(status().isConflict()); // already accepted
        mockMvc.perform(auth(post("/api/v1/events/" + eventId + "/volunteers"), v2))
                .andExpect(status().isConflict()); // full

        mockMvc.perform(auth(get("/api/v1/events").param("scope", "accepted"), v1))
                .andExpect(jsonPath("$.content[*].id", hasItem((int) eventId)));
        mockMvc.perform(auth(get("/api/v1/events/" + eventId + "/volunteers"), organizer))
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(auth(get("/api/v1/events/" + eventId + "/volunteers"), v2)).andExpect(status().isForbidden());

        // withdrawing frees the spot
        mockMvc.perform(auth(delete("/api/v1/events/" + eventId + "/volunteers/me"), v1))
                .andExpect(jsonPath("$.spotsLeft").value(1));
        mockMvc.perform(auth(post("/api/v1/events/" + eventId + "/volunteers"), v2)).andExpect(status().isOk());
    }

    @Test
    void cancellingAnEventNotifiesVolunteers() throws Exception {
        Registered organizer = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Registered volunteer = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");
        long eventId = id(mockMvc.perform(auth(post("/api/v1/events"), organizer).content(json(event("Walk", 3)))));
        mockMvc.perform(auth(post("/api/v1/events/" + eventId + "/volunteers"), volunteer)).andExpect(status().isOk());

        mockMvc.perform(auth(post("/api/v1/events/" + eventId + "/cancel"), volunteer)).andExpect(status().isForbidden());
        mockMvc.perform(auth(post("/api/v1/events/" + eventId + "/cancel"), organizer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        mockMvc.perform(auth(get("/api/v1/notifications/unread-count"), volunteer))
                .andExpect(jsonPath("$.unread").value(1));
    }

    // ---------- support requests, tasks, hours ----------

    @Test
    void requestBecomesTaskAndHoursGetVerified() throws Exception {
        Registered caregiver = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Registered volunteer = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");

        Map<String, Object> req = Map.of("title", "Grocery shopping support", "description", "Help with weekly groceries",
                "neededAt", Instant.now().plus(1, ChronoUnit.DAYS).toString(), "location", "Linz");
        long requestId = id(mockMvc.perform(auth(post("/api/v1/support-requests"), caregiver).content(json(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN")));

        mockMvc.perform(auth(get("/api/v1/support-requests"), caregiver)).andExpect(status().isForbidden());
        mockMvc.perform(auth(get("/api/v1/support-requests").param("size", "50"), volunteer))
                .andExpect(jsonPath("$.content[*].id", hasItem((int) requestId)));

        mockMvc.perform(auth(post("/api/v1/support-requests/" + requestId + "/accept"), volunteer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.taskStatus").value("UPCOMING"));
        mockMvc.perform(auth(get("/api/v1/notifications/unread-count"), caregiver))
                .andExpect(jsonPath("$.unread").value(1));

        mockMvc.perform(auth(get("/api/v1/volunteer/tasks"), volunteer))
                .andExpect(jsonPath("$.content[0].id").value(requestId));
        mockMvc.perform(auth(get("/api/v1/volunteer/dashboard"), volunteer))
                .andExpect(jsonPath("$.activeTasks").value(1));

        // hours only after completing
        Map<String, Object> hours = Map.of("supportRequestId", requestId, "hours", 2.5);
        mockMvc.perform(auth(post("/api/v1/volunteer/hours"), volunteer).content(json(hours)))
                .andExpect(status().isConflict());
        mockMvc.perform(auth(post("/api/v1/support-requests/" + requestId + "/complete"), volunteer))
                .andExpect(jsonPath("$.taskStatus").value("COMPLETED"));
        long hoursId = id(mockMvc.perform(auth(post("/api/v1/volunteer/hours"), volunteer).content(json(hours)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING")));
        mockMvc.perform(auth(post("/api/v1/volunteer/hours"), volunteer).content(json(hours)))
                .andExpect(status().isConflict()); // only once

        // the volunteer can't verify their own hours; the requester can
        mockMvc.perform(auth(post("/api/v1/volunteer/hours/" + hoursId + "/verify"), volunteer))
                .andExpect(status().isForbidden());
        mockMvc.perform(auth(get("/api/v1/volunteer/hours/pending-verification"), caregiver))
                .andExpect(jsonPath("$[*].id", hasItem((int) hoursId)));
        mockMvc.perform(auth(post("/api/v1/volunteer/hours/" + hoursId + "/verify"), caregiver))
                .andExpect(jsonPath("$.status").value("VERIFIED"));

        mockMvc.perform(auth(get("/api/v1/volunteer/dashboard"), volunteer))
                .andExpect(jsonPath("$.verifiedHours").value(2.5))
                .andExpect(jsonPath("$.activeTasks").value(0));
    }

    @Test
    void hoursForAPastEventMarkAttendance() throws Exception {
        Registered organizer = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Registered volunteer = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");
        long eventId = id(mockMvc.perform(auth(post("/api/v1/events"), organizer).content(json(event("Activity", 2)))));
        mockMvc.perform(auth(post("/api/v1/events/" + eventId + "/volunteers"), volunteer)).andExpect(status().isOk());

        Map<String, Object> hours = Map.of("eventId", eventId, "hours", 3);
        mockMvc.perform(auth(post("/api/v1/volunteer/hours"), volunteer).content(json(hours)))
                .andExpect(status().isConflict()); // event hasn't happened yet

        // move the event into the past
        tx.executeWithoutResult(s -> eventRepository.findById(eventId).orElseThrow()
                .setStartsAt(Instant.now().minus(2, ChronoUnit.HOURS)));

        long hoursId = id(mockMvc.perform(auth(post("/api/v1/volunteer/hours"), volunteer).content(json(hours)))
                .andExpect(status().isCreated()));
        mockMvc.perform(auth(post("/api/v1/volunteer/hours/" + hoursId + "/verify"), organizer))
                .andExpect(status().isOk());

        assertThat(eventVolunteerRepository.findByEventIdAndVolunteerId(eventId, volunteer.id()))
                .get().extracting(s -> s.getStatus()).isEqualTo(EventVolunteerStatus.ATTENDED);
    }

    @Test
    void hoursNeedExactlyOneSource() throws Exception {
        Registered volunteer = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");
        mockMvc.perform(auth(post("/api/v1/volunteer/hours"), volunteer)
                        .content(json(Map.of("eventId", 1, "supportRequestId", 2, "hours", 1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.oneSource").exists());
    }

    // ---------- helpers ----------

    private static Map<String, Object> event(String title, int volunteersNeeded) {
        Map<String, Object> m = new HashMap<>();
        m.put("title", title);
        m.put("details", "Join us for a relaxed afternoon.");
        m.put("startsAt", Instant.now().plus(7, ChronoUnit.DAYS).toString());
        m.put("location", "Linz");
        m.put("contactInfo", "organizer@example.com");
        m.put("volunteersNeeded", volunteersNeeded);
        return m;
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder req, Registered user) {
        return req.header("Authorization", "Bearer " + user.token()).contentType(MediaType.APPLICATION_JSON);
    }

    private long id(ResultActions result) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
